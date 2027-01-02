package com.campusbook.auth;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import com.campusbook.user.repository.RoleRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.postgresql.util.PSQLException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@ExtendWith(OutputCaptureExtension.class)
class RegistrationIntegrationTests {

	private static final String URL = "/api/v1/auth/register";
	private static final String SECRET = " SecretĐ123! ";
	private final String email = UUID.randomUUID() + "@example.org";

	@Autowired
	private MockMvc mvc;
	@Autowired
	private ObjectMapper mapper;
	@Autowired
	private JdbcTemplate jdbc;
	@Autowired
	private PasswordEncoder encoder;
	@MockitoSpyBean
	private RoleRepository roles;

	@AfterEach
	void cleanCommittedUser() {
		jdbc.update("DELETE FROM users WHERE email = ?", email);
	}

	private ObjectNode valid() {
		return mapper.createObjectNode().put("email", email).put("password", SECRET)
				.put("displayName", "  Hoàng Minh Đăng  ");
	}

	private MvcResult submit(String body) throws Exception {
		return mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body)).andReturn();
	}

	private void safeError(MvcResult result, int status, String code) throws Exception {
		var response = result.getResponse();
		assertThat(response.getStatus()).isEqualTo(status);
		var body = mapper.readTree(response.getContentAsByteArray());
		assertThat(body.propertyNames()).containsExactlyInAnyOrder("code", "message");
		assertThat(body.get("code").asString()).isEqualTo(code);
		assertSafe(body.toString());
	}

	private void assertSafe(String text) {
		for (String marker : List.of(SECRET.strip(), "$2a$", "$2b$", "$2y$", "InjectedHash", "short42")) {
			assertThat(text.contains(marker)).isFalse();
		}
	}

	private void checkStored() {
		assertThat(jdbc.queryForList("SELECT status FROM users WHERE email = ?", String.class, email))
				.containsExactly("ACTIVE");
		assertThat(jdbc.queryForList("""
				SELECT r.code FROM user_roles ur JOIN roles r ON r.id = ur.role_id
				JOIN users u ON u.id = ur.user_id WHERE u.email = ?
				""", String.class, email)).containsExactly("USER");
	}

	private void checkAbsent() {
		assertThat(jdbc.queryForObject("SELECT count(*) FROM users WHERE email = ?", Long.class, email)).isZero();
	}

	@Test
	void registersWithOnlyUserAndNoSession(CapturedOutput output) throws Exception {
		var result = submit(valid().put("email", "  " + email.toUpperCase(Locale.ROOT) + " ").toString());
		assertThat(result.getResponse().getStatus()).isEqualTo(201);
		assertThat(result.getRequest().getSession(false)).isNull();
		checkStored();
		var row = jdbc.queryForMap("SELECT id, display_name, password_hash FROM users WHERE email = ?", email);
		assertThat(row.get("display_name")).isEqualTo("Hoàng Minh Đăng");
		String hash = (String) row.get("password_hash");
		assertThat(hash.startsWith("$2")).isTrue();
		assertThat(encoder.matches(SECRET, hash)).isTrue();
		assertThat(encoder.matches(SECRET.strip(), hash)).isFalse();
		assertThat(jdbc.queryForObject("SELECT count(*) FROM refresh_tokens WHERE user_id = ?", Long.class,
				row.get("id"))).isZero();
		String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
		assertSafe(body);
		assertThat(mapper.readTree(body)).isEqualTo(mapper.readTree("""
				{"id":%s,"email":"%s","displayName":"Hoàng Minh Đăng","roles":["USER"]}
				""".formatted(row.get("id"), email)));
		assertSafe(output.getAll());
	}

	@Test
	void preservesExactly72Bytes() throws Exception {
		String value = "Đ".repeat(36);
		assertThat(submit(valid().put("password", value).toString()).getResponse().getStatus()).isEqualTo(201);
		String hash = jdbc.queryForObject("SELECT password_hash FROM users WHERE email = ?", String.class, email);
		assertThat(encoder.matches(value, hash)).isTrue();
	}

	@Test
	void rejectsNormalizedDuplicates() throws Exception {
		assertThat(submit(valid().toString()).getResponse().getStatus()).isEqualTo(201);
		for (String duplicate : List.of(email, email.toUpperCase(Locale.ROOT), "  " + email + " ")) {
			safeError(submit(valid().put("email", duplicate).toString()), 409, "EMAIL_ALREADY_EXISTS");
		}
		checkStored();
	}

	@ParameterizedTest
	@ValueSource(strings = {"email", "password", "displayName"})
	void requiresNonBlankStrings(String field) throws Exception {
		var missing = valid();
		missing.remove(field);
		for (var body : List.of(missing, valid().putNull(field), valid().put(field, ""),
				valid().put(field, "   "), valid().put(field, "\u00a0"), valid().put(field, 123456789))) {
			safeError(submit(body.toString()), 400, "VALIDATION_ERROR");
		}
		checkAbsent();
	}

	@Test
	void rejectsInvalidValuesAndMalformedJson(CapturedOutput output) throws Exception {
		for (var body : List.of(valid().put("email", "missing-at"),
				valid().put("email", "a@" + ("b".repeat(62) + ".").repeat(4) + "vn"),
				valid().put("password", "short42"), valid().put("password", "a".repeat(73)),
				valid().put("password", "Đ".repeat(36) + "a"), valid().put("displayName", "Đ".repeat(101)))) {
			safeError(submit(body.toString()), 400, "VALIDATION_ERROR");
		}
		safeError(submit("{\"password\":\"" + SECRET + "\""), 400, "VALIDATION_ERROR");
		safeError(submit("{\"email\":\"other@example.org\"," + valid().toString().substring(1)), 400, "VALIDATION_ERROR");
		safeError(submit(valid() + " {}"), 400, "VALIDATION_ERROR");
		checkAbsent();
		assertSafe(output.getAll());
	}

	@ParameterizedTest
	@ValueSource(strings = {"role", "roles", "authorities", "roleId", "roleIds", "isAdmin", "accountStatus",
			"passwordHash", "unknown"})
	void rejectsExtraFields(String field, CapturedOutput output) throws Exception {
		for (String value : List.of("ADMIN", "USER", "InjectedHash")) {
			safeError(submit(valid().put(field, value).toString()), 400, "VALIDATION_ERROR");
		}
		var multiple = valid();
		multiple.putArray(field).add("USER").add("ADMIN");
		safeError(submit(multiple.toString()), 400, "VALIDATION_ERROR");
		checkAbsent();
		assertSafe(output.getAll());
	}

	@Test
	void onlyRegistrationPostIsPublic() throws Exception {
		for (String path : List.of(URL, "/", "/login", "/api/v1/auth/other")) {
			mvc.perform(get(path)).andExpect(status().isUnauthorized())
					.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
		}
		mvc.perform(post("/logout")).andExpect(status().isUnauthorized());
		mvc.perform(post("/other").with(user("test"))).andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FORBIDDEN"));
	}

	@Test
	void missingRoleFailsClosed() throws Exception {
		doReturn(Optional.empty()).when(roles).findByCode("USER");
		safeError(submit(valid().toString()), 500, "REGISTRATION_FAILED");
		checkAbsent();
	}

	@Test
	void rollsBackInsertWhenRoleForeignKeyFails(CapturedOutput output) throws Exception {
		// Mô phỏng vai trò vừa biến mất bằng một ID không tồn tại, không sửa bảng roles.
		var stale = roles.findByCode("USER").orElseThrow();
		ReflectionTestUtils.setField(stale, "id", -1L);
		doReturn(Optional.of(stale)).when(roles).findByCode("USER");
		var result = submit(valid().toString());
		safeError(result, 500, "REGISTRATION_FAILED");
		assertThat(result.getResolvedException()).rootCause().isInstanceOfSatisfying(PSQLException.class,
				error -> assertThat(error.getServerErrorMessage().getConstraint()).isEqualTo("fk_user_roles_role_id"));
		checkAbsent();
		assertSafe(output.getAll());
	}

	@Test
	void concurrentRequestsCollideAfterBothEmailChecks(CapturedOutput output) throws Exception {
		var role = roles.findByCode("USER");
		var barrier = new CyclicBarrier(2);
		doAnswer(call -> {
			barrier.await(10, TimeUnit.SECONDS);
			return role;
		}).when(roles).findByCode("USER");
		var workers = Executors.newFixedThreadPool(2);
		try {
			var first = workers.submit(() -> submit(valid().toString()));
			var second = workers.submit(() -> submit(valid().put("email", " " + email.toUpperCase(Locale.ROOT)).toString()));
			var results = Stream.of(first.get(20, TimeUnit.SECONDS), second.get(20, TimeUnit.SECONDS))
					.sorted(Comparator.comparingInt(r -> r.getResponse().getStatus())).toList();
			assertThat(results.getFirst().getResponse().getStatus()).isEqualTo(201);
			safeError(results.getLast(), 409, "EMAIL_ALREADY_EXISTS");
			checkStored();
			assertSafe(output.getAll());
		}
		finally {
			workers.shutdownNow();
			assertThat(workers.awaitTermination(10, TimeUnit.SECONDS)).isTrue();
		}
	}
}
