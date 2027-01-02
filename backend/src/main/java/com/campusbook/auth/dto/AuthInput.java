package com.campusbook.auth.dto;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntPredicate;

import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;

final class AuthInput {

	private AuthInput() {
	}

	static boolean isSpace(int c) {
		return Character.isWhitespace(c) || Character.isSpaceChar(c);
	}

	static String strip(String value, IntPredicate whitespace) {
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

	static boolean validPassword(String password) {
		return password != null && password.length() <= 72
				&& password.codePoints().anyMatch(c -> !isSpace(c))
				&& StandardCharsets.UTF_8.newEncoder().canEncode(password)
				&& password.getBytes(StandardCharsets.UTF_8).length <= 72;
	}

	static boolean fitsColumn(String value, int limit) {
		return value != null && value.indexOf(0) < 0 && value.codePointCount(0, value.length()) <= limit
				&& StandardCharsets.UTF_8.newEncoder().canEncode(value);
	}

	static Map<String, String> read(JsonParser parser, DeserializationContext context, Class<?> type,
			Set<String> allowed) {
		var fields = new HashMap<String, String>();
		if (!parser.hasToken(JsonToken.START_OBJECT)) {
			return context.reportInputMismatch(type, "Expected an object");
		}
		while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
			String name = parser.currentName();
			if (!allowed.contains(name) || fields.containsKey(name) || parser.nextToken() != JsonToken.VALUE_STRING) {
				return context.reportInputMismatch(type, "Invalid field");
			}
			fields.put(name, parser.getString());
		}
		if (!parser.hasToken(JsonToken.END_OBJECT)) {
			return context.reportInputMismatch(type, "Incomplete object");
		}
		return fields;
	}
}
