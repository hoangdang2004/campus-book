package com.campusbook.auth.controller;

import com.campusbook.auth.dto.RegistrationRequest;
import com.campusbook.auth.dto.RegistrationResponse;
import com.campusbook.auth.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RegistrationController {

	private final RegistrationService registrations;

	RegistrationController(RegistrationService registrations) {
		this.registrations = registrations;
	}

	@PostMapping(path = "/api/v1/auth/register", consumes = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	RegistrationResponse register(@Valid @RequestBody RegistrationRequest request) {
		return registrations.register(request);
	}
}
