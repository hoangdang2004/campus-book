package com.campusbook.auth.security;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import com.campusbook.common.ApiError;
import com.campusbook.user.AccountAccess;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.PlainJWT;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

@SpringBootTest
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@Import(JwtAuthorizationIntegrationTests.ProtectedController.class)
@ExtendWith(OutputCaptureExtension.class)
class JwtAuthorizationIntegrationTests {

	private static final String ROOT = "/test/security";
	private static final String PASSWORD = "Mật khẩu thử";
	private static final Instant NOW = Instant.now().truncatedTo(ChronoUnit.SECONDS);
	private final String email = UUID.randomUUID() + "@example.org";

	@Autowired MockMvc mvc;
	@Autowired ObjectMapper mapper;
	@Autowired JdbcTemplate db;
	@Autowired LoginProperties settings;
	@MockitoSpyBean AccountAccess accounts;
	@TestBean Clock clock;

	static Clock clock() {
		return Clock.fixed(NOW, ZoneOffset.UTC);
	}

	@TestComponent
	@RestController
	@RequestMapping(ROOT)
	static class ProtectedController {
		@RequestMapping("/authenticated")
		String identity(Authentication authentication) {
			return authentication.getName();
		}

		@GetMapping("/user")
		@PreAuthorize("hasRole('USER')")
		void user() {
		}

		@GetMapping("/admin")
		@PreAuthorize("hasRole('ADMIN')")
		void admin() {
		}

		@GetMapping("/shared")
		@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
		void shared() {
		}
	}

	@AfterEach
	void cleanup() {
		db.update("DELETE FROM users WHERE email = ?", email);
	}

	private ObjectNode credentials() {
		return mapper.createObjectNode().put("email", email).put("password", PASSWORD);
	}

	private long register() throws Exception {
		return mapper.readTree(send(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content(credentials().put("displayName", "A").toString()), 201)).get("id").asLong();
	}

	private JsonNode login() throws Exception {
		return mapper.readTree(send(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(credentials().toString()), 200));
	}

	private String send(MockHttpServletRequestBuilder request, int status) throws Exception {
		var result = mvc.perform(request).andReturn();
		assertThat(result.getRequest().getSession(false)).isNull();
		var response = result.getResponse();
		assertThat(response.getStatus()).isEqualTo(status);
		if (status >= 400) {
			assertThat(response.getContentType()).startsWith("application/json");
			var error = switch (status) {
				case 401 -> new ApiError("UNAUTHORIZED", "Vui lòng đăng nhập.");
				case 403 -> new ApiError("FORBIDDEN", "Không đủ quyền truy cập.");
				default -> new ApiError("AUTHENTICATION_FAILED", "Không thể xác thực tài khoản.");
			};
			assertThat(mapper.readTree(response.getContentAsByteArray())).isEqualTo(mapper.valueToTree(error));
			if (status == 401) {
				assertThat(response.getHeader("WWW-Authenticate")).isIn("Bearer", "Bearer error=\"invalid_token\"");
			}
		}
		return response.getContentAsString();
	}

	private String access(String token, String path, int status) throws Exception {
		return send(get(ROOT + path).header("Authorization", "Bearer " + token), status);
	}

	@Test
	void requiresBearerHeader() throws Exception {
		register();
		String token = login().get("accessToken").asString();
		send(get(ROOT + "/admin"), 401);
		send(post(ROOT + "/authenticated"), 401);
		send(get(ROOT + "/authenticated").queryParam("access_token", token), 401);
		send(get(ROOT + "/authenticated").header("Authorization", "Bearer"), 401);
		send(get("/api/v1/auth/login"), 401);
		send(get("/api/v1/auth/register"), 401);
	}

	@Test
	void requiresAnonymousRegistrationAndLogin() throws Exception {
		register();
		String token = login().get("accessToken").asString();
		for (String path : List.of("/api/v1/auth/register", "/api/v1/auth/login")) {
			send(post(path).header("Authorization", "Bearer " + token), 403);
		}
	}

	@Test
	void acceptsOnlyAuthenticatedWrites() throws Exception {
		long id = register();
		String token = login().get("accessToken").asString();
		for (var method : List.of(HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE)) {
			send(request(method, ROOT + "/authenticated"), 401);
			assertThat(send(request(method, ROOT + "/authenticated").header("Authorization", "Bearer " + token), 200))
					.isEqualTo(Long.toString(id));
		}
	}

	@Test
	void authenticatesLoginTokenWithoutSessionOrIdentityOverrides(CapturedOutput output) throws Exception {
		long id = register();
		var login = login();
		String token = login.get("accessToken").asString();
		String refresh = login.get("refreshToken").asString();
		assertThat(send(post(ROOT + "/authenticated").header("Authorization", "Bearer " + token)
				.header("X-User-Id", "0").param("userId", "0"), 200)).isEqualTo(Long.toString(id));
		send(get(ROOT + "/admin").header("Authorization", "Bearer " + token)
				.header("X-Roles", "ADMIN").param("roles", "ADMIN"), 403);
		access(token, "/user", 200);
		access(token, "/shared", 200);
		access(token, "/admin", 403);
		send(get(ROOT + "/authenticated"), 401);
		access(refresh, "/authenticated", 401);
		for (String value : List.of(token, refresh, settings.secret(), PASSWORD)) {
			assertThat(output.getAll().contains(value)).isFalse();
		}
	}

	@Test
	void enforcesIndependentCurrentRoles() throws Exception {
		long id = register();
		String original = login().get("accessToken").asString();
		db.update("INSERT INTO user_roles(user_id, role_id) SELECT ?, id FROM roles WHERE code='ADMIN'", id);
		access(original, "/admin", 200);
		String both = login().get("accessToken").asString();
		access(both, "/user", 200);
		access(both, "/admin", 200);
		db.update("DELETE FROM user_roles WHERE user_id=? AND role_id=(SELECT id FROM roles WHERE code='ADMIN')", id);
		access(both, "/admin", 403);
		access(both, "/user", 200);
		db.update("UPDATE user_roles SET role_id=(SELECT id FROM roles WHERE code='ADMIN') WHERE user_id=?", id);
		String admin = login().get("accessToken").asString();
		access(admin, "/admin", 200);
		access(admin, "/shared", 200);
		access(admin, "/user", 403);
	}

	@ParameterizedTest
	@ValueSource(strings = {"UPDATE users SET status='LOCKED' WHERE id=?", "DELETE FROM users WHERE id=?",
			"DELETE FROM user_roles WHERE user_id=?"})
	void rejectsIneligibleAccount(String change) throws Exception {
		long id = register();
		String token = login().get("accessToken").asString();
		access(token, "/authenticated", 200);
		db.update(change, id);
		access(token, "/authenticated", 401);
	}

	@Test
	void separatesDatabaseFailureFromInvalidIdentity() throws Exception {
		long id = register();
		String token = login().get("accessToken").asString();
		doThrow(new DataAccessResourceFailureException("SQL")).when(accounts).findActiveById(id);
		access(token, "/authenticated", 500);
	}

	private ObjectNode claims(long id) {
		long now = NOW.getEpochSecond();
		var claims = mapper.createObjectNode().put("sub", Long.toString(id)).put("iss", settings.issuer())
				.put("iat", now - 60).put("exp", now + 60).put("jti", UUID.randomUUID().toString());
		claims.putArray("roles").add("USER");
		return claims;
	}

	private String sign(ObjectNode claims, JWSAlgorithm algorithm, byte[] key) throws Exception {
		var jwt = new JWSObject(new JWSHeader(algorithm), new Payload(claims.toString()));
		jwt.sign(new MACSigner(key));
		return jwt.serialize();
	}

	private String sign(ObjectNode claims) throws Exception {
		return sign(claims, JWSAlgorithm.HS256, settings.signingKey().getEncoded());
	}

	@Test
	void rejectsInvalidSignaturesAndAlgorithms() throws Exception {
		var claims = claims(register());
		String valid = sign(claims);
		access(valid, "/authenticated", 200);
		int index = valid.lastIndexOf('.') + 1;
		String altered = valid.substring(0, index) + (valid.charAt(index) == 'A' ? 'B' : 'A') + valid.substring(index + 1);
		byte[] other = new byte[32];
		new SecureRandom().nextBytes(other);
		for (String invalid : List.of("bad.jwt", altered, new PlainJWT(JWTClaimsSet.parse(claims.toString())).serialize(),
				sign(claims, JWSAlgorithm.HS256, other),
				sign(claims, JWSAlgorithm.HS384, settings.signingKey().getEncoded()))) {
			access(invalid, "/authenticated", 401);
		}
	}

	@Test
	void usesInclusiveNotBeforeAndExclusiveExpiration() throws Exception {
		long id = register();
		long now = NOW.getEpochSecond();
		access(sign(claims(id).put("exp", now - 1)), "/authenticated", 401);
		access(sign(claims(id).put("exp", now)), "/authenticated", 401);
		access(sign(claims(id).put("exp", now + 1).put("nbf", now)), "/authenticated", 200);
		access(sign(claims(id).put("nbf", now + 1)), "/authenticated", 401);
		access(sign(claims(id).put("iat", now + 1)), "/authenticated", 401);
	}

	@ParameterizedTest
	@ValueSource(strings = {"sub", "iss", "iat", "exp", "jti", "roles"})
	void rejectsMissingAndMistypedClaims(String name) throws Exception {
		long id = register();
		var claims = claims(id);
		claims.remove(name);
		access(sign(claims), "/authenticated", 401);
		access(sign(claims.put(name, true)), "/authenticated", 401);
	}

	@Test
	void rejectsUntrustedIdentityAndIgnoresRoleClaims() throws Exception {
		long id = register();
		for (String subject : List.of("", "abc", "0", "-1", "+" + id, "0" + id, "9223372036854775808")) {
			access(sign(claims(id).put("sub", subject)), "/authenticated", 401);
		}
		access(sign(claims(id).put("sub", id)), "/authenticated", 401);
		access(sign(claims(id).put("iss", "other")), "/authenticated", 401);
		var claims = claims(id);
		claims.putArray("roles").add("ADMIN").add("ROLE_ADMIN").add("UNKNOWN");
		access(sign(claims), "/admin", 403);
		claims.putArray("roles").add(1);
		access(sign(claims), "/authenticated", 401);
	}
}
