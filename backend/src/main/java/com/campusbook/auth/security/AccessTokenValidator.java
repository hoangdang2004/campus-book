package com.campusbook.auth.security;

import java.text.ParseException;
import java.time.Clock;
import java.util.List;

import com.nimbusds.jwt.SignedJWT;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

record AccessTokenValidator(String issuer, Clock clock) implements OAuth2TokenValidator<Jwt> {

	@Override
	public OAuth2TokenValidatorResult validate(Jwt jwt) {
		var claims = jwt.getClaims();
		var now = clock.instant();
		if (!validIdentityAndDates(jwt)
				|| !(claims.get("jti") instanceof String id) || id.isBlank()
				|| !(claims.get("roles") instanceof List<?> roles) || roles.isEmpty()
				|| !roles.stream().allMatch(role -> role instanceof String code && !code.isBlank())
				|| jwt.getIssuedAt() == null || jwt.getIssuedAt().isAfter(now)
				|| jwt.getExpiresAt() == null || !now.isBefore(jwt.getExpiresAt())
				|| (jwt.getNotBefore() != null && now.isBefore(jwt.getNotBefore()))) {
			return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
		}
		return OAuth2TokenValidatorResult.success();
	}

	// Sau khi xác minh chữ ký, kiểm tra kiểu gốc vì Nimbus có thể đổi sub số thành chuỗi
	// và Spring có thể tự điền iat từ exp.
	private boolean validIdentityAndDates(Jwt jwt) {
		try {
			var payload = SignedJWT.parse(jwt.getTokenValue()).getPayload().toJSONObject();
			if (payload == null || !issuer.equals(payload.get("iss"))
					|| !(payload.get("sub") instanceof String subject)) {
				return false;
			}
			long id = Long.parseLong(subject);
			return id > 0 && Long.toString(id).equals(subject)
					&& payload.get("iat") instanceof Number && payload.get("exp") instanceof Number
					&& (!payload.containsKey("nbf") || payload.get("nbf") instanceof Number);
		}
		catch (ParseException | NumberFormatException invalid) {
			return false;
		}
	}
}
