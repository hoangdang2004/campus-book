package com.campusbook.auth.security;

import com.campusbook.user.AccountAccess;
import org.springframework.core.convert.converter.Converter;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public record AccountAuthenticationConverter(AccountAccess accounts) implements Converter<Jwt, JwtAuthenticationToken> {

	@Override
	public JwtAuthenticationToken convert(Jwt jwt) {
		try {
			var account = accounts.findActiveById(Long.parseLong(jwt.getSubject()))
					.orElseThrow(() -> new InvalidBearerTokenException("Tài khoản không hợp lệ."));
			var authorities = account.roles().stream()
					.map(role -> new SimpleGrantedAuthority("ROLE_" + role)).toList();
			return new JwtAuthenticationToken(jwt, authorities, Long.toString(account.id()));
		}
		catch (DataAccessException unavailable) {
			throw new OAuth2AuthenticationException(new OAuth2Error("server_error"), unavailable);
		}
	}
}
