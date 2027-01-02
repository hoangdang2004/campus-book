package com.campusbook.auth.controller;

import com.campusbook.common.ApiError;
import com.campusbook.user.EmailAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = RegistrationController.class)
class RegistrationErrors {

	@ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiError invalid() {
		return new ApiError("VALIDATION_ERROR", "Dữ liệu đăng ký không hợp lệ.");
	}

	@ExceptionHandler(EmailAlreadyExistsException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	ApiError duplicate() {
		return new ApiError("EMAIL_ALREADY_EXISTS", "Email đã được sử dụng.");
	}

	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	ApiError unexpected() {
		return new ApiError("REGISTRATION_FAILED", "Không thể tạo tài khoản.");
	}
}
