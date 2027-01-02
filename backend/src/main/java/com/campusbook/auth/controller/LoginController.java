package com.campusbook.auth.controller;

import com.campusbook.auth.dto.LoginRequest;
import com.campusbook.auth.dto.LoginResponse;
import com.campusbook.auth.service.LoginAttempts;
import com.campusbook.auth.service.LoginService;
import com.campusbook.common.ApiError;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class LoginController {

	private final LoginService logins;

	LoginController(LoginService logins) {
		this.logins = logins;
	}

	@PostMapping(path = "/api/v1/auth/login", consumes = MediaType.APPLICATION_JSON_VALUE)
	ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(logins.login(request));
	}

	@ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiError invalid() {
		return new ApiError("VALIDATION_ERROR", "Dữ liệu đăng nhập không hợp lệ.");
	}

	@ExceptionHandler(BadCredentialsException.class)
	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	ApiError denied() {
		return new ApiError("INVALID_CREDENTIALS", "Email hoặc mật khẩu không chính xác.");
	}

	@ExceptionHandler(LoginAttempts.Blocked.class)
	ResponseEntity<ApiError> blocked(LoginAttempts.Blocked blocked) {
		return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
				.header(HttpHeaders.RETRY_AFTER, Long.toString(blocked.retryAfter))
				.body(new ApiError("LOGIN_RATE_LIMIT_EXCEEDED",
						"Bạn đã đăng nhập thất bại quá nhiều lần. Vui lòng thử lại sau."));
	}

	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	ApiError unexpected() {
		return new ApiError("LOGIN_FAILED", "Không thể đăng nhập.");
	}
}
