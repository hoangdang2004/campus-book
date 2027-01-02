package com.campusbook.auth.dto;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Set;
import java.util.function.IntPredicate;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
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
		email = strip(email, c -> c == ' ');
		displayName = strip(displayName, RegistrationRequest::isSpace);
	}

	private static boolean isSpace(int c) {
		return Character.isWhitespace(c) || Character.isSpaceChar(c);
	}

	private static String strip(String value, IntPredicate whitespace) {
		if (value == null) {
			return null;
		}
		int start = 0;
		int end = value.length();
		while (start < end && whitespace.test(value.charAt(start))) {
			start++;
		}
		while (end > start && whitespace.test(value.charAt(end - 1))) {
			end--;
		}
		return value.substring(start, end);
	}

	@AssertTrue
	public boolean isValidPassword() {
		return password != null && password.length() <= 72
				&& password.codePointCount(0, password.length()) >= 8
				&& password.codePoints().anyMatch(c -> !isSpace(c))
				&& StandardCharsets.UTF_8.newEncoder().canEncode(password)
				&& password.getBytes(StandardCharsets.UTF_8).length <= 72;
	}

	@AssertTrue
	public boolean isValidText() {
		return fitsColumn(email, 254) && fitsColumn(displayName, 100);
	}

	private static boolean fitsColumn(String value, int limit) {
		return value != null && value.indexOf(0) < 0 && value.codePointCount(0, value.length()) <= limit
				&& StandardCharsets.UTF_8.newEncoder().canEncode(value);
	}

	@Override
	public String toString() {
		return "RegistrationRequest[redacted]";
	}

	// Chỉ áp dụng hợp đồng JSON chặt cho đăng ký, kể cả khi Jackson cho phép ép kiểu.
	static class Reader extends ValueDeserializer<RegistrationRequest> {
		private static final Set<String> FIELDS = Set.of("email", "password", "displayName");

		@Override
		public RegistrationRequest deserialize(JsonParser parser, DeserializationContext context) {
			var fields = new HashMap<String, String>();
			if (!parser.hasToken(JsonToken.START_OBJECT)) {
				return context.reportInputMismatch(RegistrationRequest.class, "Expected an object");
			}
			while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
				String name = parser.currentName();
				if (!FIELDS.contains(name) || fields.containsKey(name) || parser.nextToken() != JsonToken.VALUE_STRING) {
					return context.reportInputMismatch(RegistrationRequest.class, "Invalid registration field");
				}
				fields.put(name, parser.getString());
			}
			if (!parser.hasToken(JsonToken.END_OBJECT)) {
				return context.reportInputMismatch(RegistrationRequest.class, "Incomplete object");
			}
			return new RegistrationRequest(fields.get("email"), fields.get("password"), fields.get("displayName"));
		}
	}
}
