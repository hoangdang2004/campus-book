package com.campusbook.auth;

import com.campusbook.auth.dto.RegistrationRequest;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationRequestTests {

	@Test
	void keepsPasswordExactAndOutOfDiagnostics() {
		String secret = " AbcĐ123 ";
		var request = new RegistrationRequest("  A@example.org  ", secret, "  Đăng  ");
		assertThat(request.email()).isEqualTo("A@example.org");
		assertThat(request.displayName()).isEqualTo("Đăng");
		assertThat(request.password().equals(secret)).isTrue();
		assertThat(request.toString().contains(secret)).isFalse();
		assertThat(JsonMapper.builder().build().writeValueAsString(request)).doesNotContain("password");
	}

	@Test
	void countsUnicodeCodePointsAndUtf8BytesSeparately() {
		try (var factory = Validation.buildDefaultValidatorFactory()) {
			var validator = factory.getValidator();
			for (String value : new String[]{"😀".repeat(8), "Đ".repeat(36), "a".repeat(72)}) {
				assertThat(validator.validate(new RegistrationRequest("a@example.org", value, "😀".repeat(100))))
						.isEmpty();
			}
			for (String value : new String[]{"😀".repeat(7), "Đ".repeat(36) + "a", "a".repeat(73), "12345678\uD800"}) {
				assertThat(validator.validate(new RegistrationRequest("a@example.org", value, "A")).isEmpty())
						.isFalse();
			}
		}
	}
}
