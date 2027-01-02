package com.campusbook.auth.service;

import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import com.campusbook.auth.dto.LoginResponse;
import com.campusbook.auth.entity.RefreshToken;
import com.campusbook.auth.repository.RefreshTokenRepository;
import com.campusbook.auth.security.LoginProperties;
import com.campusbook.user.AccountAccess;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SessionIssuer {

	private final AccountAccess accounts;
	private final RefreshTokenRepository sessions;
	private final RefreshTokens refresh;
	private final JwtEncoder encoder;
	private final LoginProperties settings;
	private final Clock clock;

	SessionIssuer(AccountAccess accounts, RefreshTokenRepository sessions, RefreshTokens refresh,
			JwtEncoder encoder, LoginProperties settings, Clock clock) {
		this.accounts = accounts;
		this.sessions = sessions;
		this.refresh = refresh;
		this.encoder = encoder;
		this.settings = settings;
		this.clock = clock;
	}

	@Transactional
	public LoginResponse issue(AccountAccess.Credentials verified) {
		var account = accounts.lockForLogin(verified)
				.orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
		var now = clock.instant();
		var issuedAt = now.truncatedTo(ChronoUnit.SECONDS);
		String token = refresh.generate();
		sessions.saveAndFlush(new RefreshToken(account.id(), refresh.digest(token), now.plus(settings.refreshTokenTtl())));

		var claims = JwtClaimsSet.builder()
				.subject(Long.toString(account.id()))
				.claim("roles", account.roles().stream().sorted().toList())
				.issuer(settings.issuer())
				.id(UUID.randomUUID().toString())
				.issuedAt(issuedAt)
				.expiresAt(issuedAt.plus(settings.accessTokenTtl()))
				.build();
		var header = JwsHeader.with(MacAlgorithm.HS256).build();
		var jwt = encoder.encode(JwtEncoderParameters.from(header, claims));
		return new LoginResponse(jwt.getTokenValue(), token, "Bearer", settings.accessTokenTtl().toSeconds());
	}
}
