package com.campusbook.auth.dto;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

@JsonDeserialize(using = LoginRequest.Reader.class)
public record LoginRequest(
		@NotBlank @Email String email,
		@NotBlank @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String password) {

	public LoginRequest {
		// btrim của V1 chỉ bỏ dấu cách U+0020. PostgreSQL thực hiện lower.
		email = AuthInput.strip(email, c -> c == ' ');
	}

	@AssertTrue
	public boolean isValidPassword() {
		return AuthInput.validPassword(password);
	}

	@AssertTrue
	public boolean isValidText() {
		return AuthInput.fitsColumn(email, 254);
	}

	@Override
	public String toString() {
		return "LoginRequest[redacted]";
	}

	static class Reader extends ValueDeserializer<LoginRequest> {
		private static final Set<String> FIELDS = Set.of("email", "password");

		@Override
		public LoginRequest deserialize(JsonParser parser, DeserializationContext context) {
			var fields = AuthInput.read(parser, context, LoginRequest.class, FIELDS);
			return new LoginRequest(fields.get("email"), fields.get("password"));
		}
	}
}
