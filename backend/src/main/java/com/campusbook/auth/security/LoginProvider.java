package com.campusbook.auth.security;

import java.util.List;

import com.campusbook.user.AccountAccess;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

final class LoginProvider implements AuthenticationProvider {

	private final AccountAccess accounts;
	private final PasswordEncoder encoder;
	private final String dummyHash;

	LoginProvider(AccountAccess accounts, PasswordEncoder encoder) {
		this.accounts = accounts;
		this.encoder = encoder;
		this.dummyHash = encoder.encode("unused");
	}

	@Override
	public Authentication authenticate(Authentication authentication) {
		var credentials = accounts.credentials(authentication.getName());
		// Cùng chi phí BCrypt cho email chưa tồn tại như DaoAuthenticationProvider.
		String hash = credentials.map(AccountAccess.Credentials::passwordHash).orElse(dummyHash);
		if (!encoder.matches((String) authentication.getCredentials(), hash) || credentials.isEmpty()) {
			throw new BadCredentialsException("Invalid credentials");
		}
		return UsernamePasswordAuthenticationToken.authenticated(credentials.get(), null, List.of());
	}

	@Override
	public boolean supports(Class<?> type) {
		return UsernamePasswordAuthenticationToken.class.isAssignableFrom(type);
	}
}
