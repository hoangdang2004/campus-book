package com.campusbook.auth.security;

import java.time.Clock;

import com.campusbook.user.AccountAccess;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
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
	JwtEncoder jwtEncoder(LoginProperties properties) {
		return NimbusJwtEncoder.withSecretKey(properties.signingKey()).build();
	}
}
