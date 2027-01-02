package com.campusbook.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.campusbook.auth.dto.LoginRequest;
import com.campusbook.auth.dto.LoginResponse;
import com.campusbook.auth.security.LoginProperties;
import com.campusbook.user.AccountAccess;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest(properties = {"auth.max-attempts=2", "auth.access-token-ttl=3m", "auth.refresh-token-ttl=1d"})
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@ExtendWith(OutputCaptureExtension.class)
class LoginIntegrationTests {

	private static final String URL = "/api/v1/auth/login";
	private static final String PASSWORD = " ĐăngNhập! ";
	private final String email = UUID.randomUUID() + "@example.org";

	@Autowired MockMvc mvc;
	@Autowired ObjectMapper mapper;
	@Autowired JdbcTemplate db;
	@Autowired LoginProperties settings;
	@Autowired AccountAccess accounts;
	@Autowired SessionIssuer issuer;
	@MockitoSpyBean JwtEncoder encoder;
	@MockitoSpyBean RefreshTokens refresh;

	@AfterEach
	void cleanup() {
		db.update("DELETE FROM users WHERE email = ?", email);
	}

	private long register() throws Exception {
		var body = mapper.createObjectNode().put("email", email).put("password", PASSWORD).put("displayName", "A");
		var response = mvc.perform(post("/api/v1/auth/register").contentType("application/json")
				.content(body.toString())).andReturn().getResponse();
		return json(response, 201).get("id").asLong();
	}

	private MockHttpServletResponse submit(String body) throws Exception {
		var result = mvc.perform(post(URL).contentType("application/json").content(body)).andReturn();
		assertThat(result.getRequest().getSession(false)).isNull();
		return result.getResponse();
	}

	private MockHttpServletResponse login(String address, String password) throws Exception {
		return submit(mapper.createObjectNode().put("email", address).put("password", password).toString());
	}

	private JsonNode json(MockHttpServletResponse response, int status) {
		assertThat(response.getStatus()).isEqualTo(status);
		return mapper.readTree(response.getContentAsByteArray());
	}

	private String error(MockHttpServletResponse response, int status, String code) {
		var body = json(response, status);
		assertThat(body.propertyNames()).containsExactlyInAnyOrder("code", "message");
		assertThat(body.get("code").asString()).isEqualTo(code);
		assertThat(body.get("message").asString()).isNotBlank();
		return body.toString();
	}

	private int sessions() {
		return db.queryForObject("""
				SELECT count(*) FROM refresh_tokens t JOIN users u ON t.user_id=u.id WHERE u.email=?
				""", Integer.class, email);
	}

	@ParameterizedTest
	@ValueSource(strings = {"USER", "ADMIN"})
	void signsAndPersists(String role, CapturedOutput output) throws Exception {
		long id = register();
		if (role.equals("ADMIN")) {
			db.update("UPDATE user_roles SET role_id=(SELECT id FROM roles WHERE code='ADMIN') WHERE user_id=?", id);
		}
		var start = Instant.now().minusSeconds(1);
		var response = login("  " + email.toUpperCase(Locale.ROOT) + " ", PASSWORD);
		var body = json(response, 200);
		assertThat(response.getHeader("Cache-Control")).contains("no-store");
		assertThat(body.propertyNames()).containsExactlyInAnyOrder("accessToken", "refreshToken", "tokenType", "expiresIn");
		assertThat(body.get("tokenType").asString()).isEqualTo("Bearer");
		assertThat(body.get("expiresIn").asLong()).isEqualTo(180);
		String access = body.get("accessToken").asString();
		String raw = body.get("refreshToken").asString();
		var jwt = SignedJWT.parse(access);
		assertThat(jwt.getHeader().getAlgorithm()).isEqualTo(JWSAlgorithm.HS256);
		assertThat(jwt.verify(new MACVerifier(Base64.getDecoder().decode(settings.secret())))).isTrue();
		var claims = jwt.getJWTClaimsSet();
		assertThat(claims.getClaims().keySet()).containsExactlyInAnyOrder("sub", "roles", "iss", "iat", "exp", "jti");
		assertThat(claims.getSubject()).isEqualTo(Long.toString(id));
		assertThat(claims.getStringListClaim("roles")).containsExactly(role);
		assertThat(claims.getIssuer()).isEqualTo(settings.issuer());
		assertThat(claims.getJWTID()).isNotBlank();
		var issued = claims.getIssueTime().toInstant();
		assertThat(issued).isBetween(start, Instant.now());
		assertThat(claims.getExpirationTime().toInstant()).isEqualTo(issued.plusSeconds(180));

		assertThat(sessions()).isOne();
		assertThat(Base64.getUrlDecoder().decode(raw).length).isEqualTo(32);
		byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
		var row = db.queryForMap("SELECT * FROM refresh_tokens WHERE user_id=?", id);
		assertThat((byte[]) row.get("token_hash")).hasSize(32).isEqualTo(digest);
		assertThat(row.get("revoked_at")).isNull();
		assertThat(((java.sql.Timestamp) row.get("created_at")).toInstant()).isBetween(start, Instant.now());
		assertThat(((java.sql.Timestamp) row.get("expires_at")).toInstant())
				.isBetween(issued.plus(Duration.ofDays(1)), issued.plusSeconds(86401));
		var request = new LoginRequest(email, PASSWORD);
		var result = new LoginResponse(access, raw, "Bearer", 180);
		for (String value : List.of(access, raw, PASSWORD.strip(), settings.secret(), "$2a$")) {
			assertThat((output.getAll() + request + result + settings).contains(value)).isFalse();
		}
		assertThat(mapper.writeValueAsString(request).contains(PASSWORD)).isFalse();
	}

	@Test
	void preservesIndependentSessions() throws Exception {
		register();
		var first = json(login(email, PASSWORD), 200);
		var second = json(login(email, PASSWORD), 200);
		for (String field : List.of("accessToken", "refreshToken")) {
			assertThat(first.get(field).equals(second.get(field))).isFalse();
		}
		assertThat(sessions()).isEqualTo(2);
		assertThat(db.queryForObject("""
				SELECT count(*) FROM refresh_tokens WHERE revoked_at IS NULL
				AND user_id=(SELECT id FROM users WHERE email=?)
				""", Integer.class, email)).isEqualTo(2);
	}

	@Test
	void uniformErrorsAndIndependentLimits(CapturedOutput output) throws Exception {
		register();
		String unknown = "x" + email;
		var wrong = error(login(email, PASSWORD.strip()), 401, "INVALID_CREDENTIALS");
		for (int i = 0; i < 2; i++) {
			assertThat(error(login(unknown, PASSWORD), 401, "INVALID_CREDENTIALS")).isEqualTo(wrong);
		}
		error(login(unknown, PASSWORD), 429, "LOGIN_RATE_LIMIT_EXCEEDED");
		assertThat(error(login(" " + email.toUpperCase(Locale.ROOT), "wrong"), 401, "INVALID_CREDENTIALS"))
				.isEqualTo(wrong);
		var blocked = login(email, PASSWORD);
		error(blocked, 429, "LOGIN_RATE_LIMIT_EXCEEDED");
		assertThat(Long.parseLong(blocked.getHeader("Retry-After"))).isPositive();
		assertThat(sessions()).isZero();
		assertThat(output.getAll().contains(PASSWORD.strip())).isFalse();
	}

	@Test
	void successClearsFailures() throws Exception {
		register();
		for (int i = 0; i < 2; i++) {
			error(login(email, "wrong"), 401, "INVALID_CREDENTIALS");
			json(login(email, PASSWORD), 200);
		}
	}

	@ParameterizedTest
	@ValueSource(strings = {"UPDATE users SET status='LOCKED' WHERE id=?", "DELETE FROM user_roles WHERE user_id=?"})
	void ineligibleAccounts(String sql) throws Exception {
		db.update(sql, register());
		for (int i = 0; i < 2; i++) {
			error(login(email, PASSWORD), 401, "INVALID_CREDENTIALS");
		}
		error(login(email, PASSWORD), 429, "LOGIN_RATE_LIMIT_EXCEEDED");
		assertThat(sessions()).isZero();
	}

	@ParameterizedTest
	@ValueSource(strings = {"status='LOCKED'", "password_hash='changed'"})
	void rechecksCredentialsAfterVerification(String change) throws Exception {
		long id = register();
		var snapshot = accounts.credentials(email).orElseThrow();
		db.update("UPDATE users SET " + change + " WHERE id=?", id);
		org.assertj.core.api.Assertions.assertThatThrownBy(() -> issuer.issue(snapshot))
				.isInstanceOf(org.springframework.security.authentication.BadCredentialsException.class);
		assertThat(sessions()).isZero();
	}

	@Test
	void rejectsInvalidInput() throws Exception {
		register();
		var valid = mapper.createObjectNode().put("email", email).put("password", PASSWORD);
		for (String body : List.of("{", "{}", "{\"password\":\"x\"}", "{\"email\":\"a@example.org\"}",
				valid + " {}", valid.deepCopy().put("email", "bad").toString(),
				valid.deepCopy().put("password", "Đ".repeat(37)).toString(),
				valid.deepCopy().put("password", 123).toString(),
				valid.deepCopy().put("id", 1).toString(), valid.deepCopy().put("roles", "ADMIN").toString(),
				"{\"email\":\"other@example.org\"," + valid.toString().substring(1))) {
			error(submit(body), 400, "VALIDATION_ERROR");
		}
		assertThat(sessions()).isZero();
	}

	@Test
	void rollsBackFlushedSessionOnSigningFailure() throws Exception {
		register();
		doThrow(new IllegalStateException()).when(encoder).encode(any());
		error(login(email, PASSWORD), 500, "LOGIN_FAILED");
		assertThat(sessions()).isZero();
	}

	@Test
	void duplicateDigestFailsWithoutReturningTokens() throws Exception {
		register();
		String raw = json(login(email, PASSWORD), 200).get("refreshToken").asString();
		doReturn(raw).when(refresh).generate();
		error(login(email, PASSWORD), 500, "LOGIN_FAILED");
		assertThat(sessions()).isOne();
	}

	@Test
	void noFormOrBasic() throws Exception {
		for (String path : List.of(URL, "/login", "/")) {
			var response = mvc.perform(get(path).header("Authorization", "Basic dGVzdDp0ZXN0")).andReturn().getResponse();
			error(response, 401, "UNAUTHORIZED");
			assertThat(response.getHeader("WWW-Authenticate")).isEqualTo("Bearer");
		}
	}

	@Test
	void challengesUnsupportedSchemesWithoutReportingAnInvalidBearerToken() throws Exception {
		for (String header : List.of("Digest example", "BearerOther example")) {
			var response = mvc.perform(post("/").header("Authorization", header)).andReturn().getResponse();
			error(response, 401, "UNAUTHORIZED");
			assertThat(response.getHeaders("WWW-Authenticate")).containsExactly("Bearer");
		}
		var invalid = mvc.perform(get("/").header("Authorization", "bEaReR invalid")).andReturn().getResponse();
		error(invalid, 401, "UNAUTHORIZED");
		assertThat(invalid.getHeaders("WWW-Authenticate")).containsExactly("Bearer error=\"invalid_token\"");
	}
}
