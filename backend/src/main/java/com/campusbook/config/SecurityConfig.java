package com.campusbook.config;

import java.io.IOException;

import com.campusbook.common.ApiError;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
	SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper mapper) throws Exception {
		var registration = PathPatternRequestMatcher.withDefaults()
				.matcher(HttpMethod.POST, "/api/v1/auth/register");
		var login = PathPatternRequestMatcher.withDefaults()
				.matcher(HttpMethod.POST, "/api/v1/auth/login");
		return http
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.formLogin(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				// Hai POST công khai không dùng cookie xác thực.
				.csrf(csrf -> csrf.ignoringRequestMatchers(registration, login))
				.authorizeHttpRequests(requests -> requests
						.requestMatchers(registration, login).permitAll()
						.anyRequest().authenticated())
				.exceptionHandling(errors -> errors
						.authenticationEntryPoint((request, response, cause) -> unauthorized(response, mapper))
						.accessDeniedHandler((request, response, cause) -> {
							// CSRF có thể từ chối yêu cầu trước AnonymousAuthenticationFilter.
							if (SecurityContextHolder.getContext().getAuthentication() == null) {
								unauthorized(response, mapper);
							}
							else {
								write(response, mapper, 403, new ApiError("FORBIDDEN", "Không đủ quyền truy cập."));
							}
						}))
				.build();
	}

	private void unauthorized(HttpServletResponse response, ObjectMapper mapper) throws IOException {
		write(response, mapper, 401, new ApiError("UNAUTHORIZED", "Vui lòng đăng nhập."));
	}

	private void write(HttpServletResponse response, ObjectMapper mapper, int status, ApiError error)
			throws IOException {
		response.setStatus(status);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		mapper.writeValue(response.getOutputStream(), error);
	}
}
