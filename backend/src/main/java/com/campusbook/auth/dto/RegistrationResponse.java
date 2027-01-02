package com.campusbook.auth.dto;

import java.util.Set;

public record RegistrationResponse(long id, String email, String displayName, Set<String> roles) {
}
