package com.campusbook.auth.security;

import java.time.Duration;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("auth")
public record LoginProperties(String secret, String issuer, Duration accessTokenTtl, Duration refreshTokenTtl,
		int maxAttempts, Duration attemptWindow, Duration blockDuration) {

	public LoginProperties {
		if (issuer == null || issuer.isBlank() || maxAttempts < 1 || !valid(accessTokenTtl)
				|| !valid(refreshTokenTtl) || !valid(attemptWindow) || !valid(blockDuration)) {
			throw new IllegalArgumentException("Invalid auth issuer, threshold or duration");
		}
	}

	private static boolean valid(Duration duration) {
		return duration != null && duration.isPositive() && duration.getNano() == 0
				&& duration.getSeconds() <= Integer.MAX_VALUE;
	}

	SecretKey signingKey() {
		byte[] key;
		try {
			key = Base64.getDecoder().decode(secret == null ? "" : secret);
		}
		catch (IllegalArgumentException invalid) {
			throw new IllegalArgumentException("JWT_SECRET must be Base64");
		}
		if (key.length < 32 || isConstant(key)) {
			throw new IllegalArgumentException("JWT_SECRET requires at least 32 random bytes");
		}
		return new SecretKeySpec(key, "HmacSHA256");
	}

	private static boolean isConstant(byte[] key) {
		for (byte value : key) {
			if (value != key[0]) {
				return false;
			}
		}
		return true;
	}

	@Override
	public String toString() {
		return "LoginProperties[redacted]";
	}
}
