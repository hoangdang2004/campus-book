package com.campusbook.user;

import java.util.function.Supplier;

public interface AccountCreation {

	// Chỉ yêu cầu auth băm mật khẩu sau khi đã kiểm tra email và vai trò.
	CreatedAccount create(String email, String displayName, Supplier<String> passwordHash);

	record CreatedAccount(long id, String email, String role) {
	}
}
