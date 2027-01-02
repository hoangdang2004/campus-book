package com.campusbook.auth.service;

import java.util.Set;

import com.campusbook.auth.dto.RegistrationRequest;
import com.campusbook.auth.dto.RegistrationResponse;
import com.campusbook.user.AccountCreation;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

	private final AccountCreation accounts;
	private final PasswordEncoder encoder;

	RegistrationService(AccountCreation accounts, PasswordEncoder encoder) {
		this.accounts = accounts;
		this.encoder = encoder;
	}

	public RegistrationResponse register(RegistrationRequest request) {
		var account = accounts.create(request.email(), request.displayName(), () -> encoder.encode(request.password()));
		return new RegistrationResponse(account.id(), account.email(), request.displayName(), Set.of(account.role()));
	}
}
