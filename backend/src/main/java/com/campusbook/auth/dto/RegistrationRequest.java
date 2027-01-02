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

@JsonDeserialize(using = RegistrationRequest.Reader.class)
public record RegistrationRequest(
		@NotBlank @Email String email,
		@NotBlank @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String password,
		@NotBlank String displayName) {

	public RegistrationRequest {
		// btrim của V1 chỉ bỏ dấu cách U+0020. PostgreSQL thực hiện lower.
		email = AuthInput.strip(email, c -> c == ' ');
		displayName = AuthInput.strip(displayName, AuthInput::isSpace);
	}

	@AssertTrue
	public boolean isValidPassword() {
		return AuthInput.validPassword(password) && password.codePointCount(0, password.length()) >= 8;
	}

	@AssertTrue
	public boolean isValidText() {
		return AuthInput.fitsColumn(email, 254) && AuthInput.fitsColumn(displayName, 100);
	}

	@Override
	public String toString() {
		return "RegistrationRequest[redacted]";
	}

	static class Reader extends ValueDeserializer<RegistrationRequest> {
		private static final Set<String> FIELDS = Set.of("email", "password", "displayName");

		@Override
		public RegistrationRequest deserialize(JsonParser parser, DeserializationContext context) {
			var fields = AuthInput.read(parser, context, RegistrationRequest.class, FIELDS);
			return new RegistrationRequest(fields.get("email"), fields.get("password"), fields.get("displayName"));
		}
	}
}
