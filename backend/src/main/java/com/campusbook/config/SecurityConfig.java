package com.campusbook.config;

import java.io.IOException;

import com.campusbook.auth.security.AccountAuthenticationConverter;
import com.campusbook.common.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import tools.jackson.databind.ObjectMapper;

@EnableMethodSecurity
@Configuration(proxyBeanMethods = false)
class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
	SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper mapper,
			AccountAuthenticationConverter converter) throws Exception {
		var registration = PathPatternRequestMatcher.withDefaults()
				.matcher(HttpMethod.POST, "/api/v1/auth/register");
		var login = PathPatternRequestMatcher.withDefaults()
				.matcher(HttpMethod.POST, "/api/v1/auth/login");
		AuthenticationEntryPoint entryPoint = (request, response, cause) -> {
			if (cause instanceof OAuth2AuthenticationException oauth
					&& "server_error".equals(oauth.getError().getErrorCode())) {
				write(response, mapper, 500, new ApiError("AUTHENTICATION_FAILED", "Không thể xác thực tài khoản."));
				return;
			}
			unauthorized(request, response, mapper);
		};
		AccessDeniedHandler denied = (request, response, cause) -> {
			// CSRF có thể từ chối trước khi bộ lọc xác thực được chạy.
			if (SecurityContextHolder.getContext().getAuthentication() == null) {
				unauthorized(request, response, mapper);
				return;
			}
			write(response, mapper, 403, new ApiError("FORBIDDEN", "Không đủ quyền truy cập."));
		};
		return http
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.formLogin(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				// Resource Server tự miễn CSRF cho Bearer. Không lưu mã CSRF trong phiên HTTP.
				.csrf(csrf -> csrf.csrfTokenRepository(new CookieCsrfTokenRepository())
						.ignoringRequestMatchers(registration, login))
				.authorizeHttpRequests(requests -> requests
						.requestMatchers(registration, login).anonymous()
						.anyRequest().authenticated())
				.exceptionHandling(errors -> errors.authenticationEntryPoint(entryPoint).accessDeniedHandler(denied))
				.oauth2ResourceServer(resource -> resource
						.jwt(jwt -> jwt.jwtAuthenticationConverter(converter))
						.authenticationEntryPoint(entryPoint)
						.accessDeniedHandler(denied))
				.build();
	}

	private void unauthorized(HttpServletRequest request, HttpServletResponse response, ObjectMapper mapper)
			throws IOException {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		boolean bearer = "Bearer".equalsIgnoreCase(header)
				|| (header != null && header.regionMatches(true, 0, "Bearer ", 0, 7));
		response.setHeader(HttpHeaders.WWW_AUTHENTICATE, bearer ? "Bearer error=\"invalid_token\"" : "Bearer");
		write(response, mapper, 401, new ApiError("UNAUTHORIZED", "Vui lòng đăng nhập."));
	}

	private void write(HttpServletResponse response, ObjectMapper mapper, int status, ApiError error)
			throws IOException {
		response.setStatus(status);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		mapper.writeValue(response.getOutputStream(), error);
	}
}
