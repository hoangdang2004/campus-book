package com.campusbook.auth.service;

import com.campusbook.auth.dto.LoginRequest;
import com.campusbook.auth.dto.LoginResponse;
import com.campusbook.user.AccountAccess;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

	private final AccountAccess accounts;
	private final LoginAttempts attempts;
	private final AuthenticationManager manager;
	private final SessionIssuer sessions;

	LoginService(AccountAccess accounts, LoginAttempts attempts, AuthenticationManager manager, SessionIssuer sessions) {
		this.accounts = accounts;
		this.attempts = attempts;
		this.manager = manager;
		this.sessions = sessions;
	}

	public LoginResponse login(LoginRequest request) {
		String email = accounts.normalize(request.email());
		return attempts.run(email, () -> {
			var input = UsernamePasswordAuthenticationToken.unauthenticated(email, request.password());
			var verified = manager.authenticate(input);
			return sessions.issue((AccountAccess.Credentials) verified.getPrincipal());
		});
	}
}
