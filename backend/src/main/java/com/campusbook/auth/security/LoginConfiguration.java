package com.campusbook.auth.security;

import java.time.Clock;
import javax.crypto.SecretKey;

import com.campusbook.user.AccountAccess;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(LoginProperties.class)
class LoginConfiguration {

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

	@Bean
	AuthenticationManager loginManager(AccountAccess accounts, PasswordEncoder encoder) {
		return new ProviderManager(new LoginProvider(accounts, encoder));
	}

	@Bean
	SecretKey signingKey(LoginProperties properties) {
		return properties.signingKey();
	}

	@Bean
	JwtEncoder jwtEncoder(SecretKey signingKey) {
		return NimbusJwtEncoder.withSecretKey(signingKey).build();
	}

	@Bean
	JwtDecoder jwtDecoder(SecretKey signingKey, LoginProperties properties, Clock clock) {
		var decoder = NimbusJwtDecoder.withSecretKey(signingKey).macAlgorithm(MacAlgorithm.HS256).build();
		decoder.setJwtValidator(new AccessTokenValidator(properties.issuer(), clock));
		return decoder;
	}
}
