package com.campusbook.auth.security;

import java.time.Duration;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoginPropertiesTests {

	private final Duration ttl = Duration.ofMinutes(15);

	@Test
	void rejectsInvalidSigningMaterial() {
		for (String secret : new String[]{"", "!invalid", Base64.getEncoder().encodeToString(new byte[31]),
				Base64.getEncoder().encodeToString(new byte[32])}) {
			assertThatThrownBy(() -> new LoginProperties(secret, "test", ttl, ttl, 5, ttl, ttl).signingKey())
					.isInstanceOf(IllegalArgumentException.class);
		}
	}

	@ParameterizedTest
	@ValueSource(longs = {-1000, 0, 500})
	void rejectsInvalidDurations(long millis) {
		var invalid = Duration.ofMillis(millis);
		assertThatThrownBy(() -> new LoginProperties("", "test", invalid, ttl, 5, ttl, ttl))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new LoginProperties("", "test", ttl, invalid, 5, ttl, ttl))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new LoginProperties("", "test", ttl, ttl, 5, invalid, ttl))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new LoginProperties("", "test", ttl, ttl, 5, ttl, invalid))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void rejectsZeroThresholdAndBlankIssuer() {
		assertThatThrownBy(() -> new LoginProperties("", "test", ttl, ttl, 0, ttl, ttl))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new LoginProperties("", " ", ttl, ttl, 5, ttl, ttl))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
