package com.campusbook.user.service;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.campusbook.user.AccountAccess;
import com.campusbook.user.entity.User;
import com.campusbook.user.repository.UserRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
class AccountAccessService implements AccountAccess {

	private final UserRepository users;
	private final JdbcClient db;

	AccountAccessService(UserRepository users, JdbcClient db) {
		this.users = users;
		this.db = db;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Account> findByEmail(String email) {
		return users.findByEmail(email).map(user -> new Account(
				user.getId(), user.getStatus() == User.Status.ACTIVE,
				user.getAssignments().stream()
						.map(assignment -> assignment.getRole().getCode())
						.collect(Collectors.toSet())));
	}

	@Override
	public Optional<Account> findActiveById(long id) {
		var roles = db.sql("""
				SELECT r.code FROM users u
				JOIN user_roles ur ON ur.user_id = u.id
				JOIN roles r ON r.id = ur.role_id
				WHERE u.id = ? AND u.status = 'ACTIVE' AND r.code IN ('USER', 'ADMIN')
				""").param(id).query(String.class).list();
		return roles.isEmpty() ? Optional.empty() : Optional.of(new Account(id, true, Set.copyOf(roles)));
	}

	@Override
	public String normalize(String email) {
		return db.sql("SELECT lower(btrim(?))").param(email).query(String.class).single();
	}

	@Override
	public Optional<Credentials> credentials(String normalizedEmail) {
		return db.sql("SELECT id, email, password_hash FROM users WHERE email = ?")
				.param(normalizedEmail).query(Credentials.class).optional();
	}

	@Override
	@Transactional(propagation = Propagation.MANDATORY)
	public Optional<Account> lockForLogin(Credentials verified) {
		// Khóa tài khoản trước để chặn thay đổi trạng thái và việc thêm quyền qua khóa ngoại.
		var current = db.sql("""
				SELECT id, email, password_hash FROM users
				WHERE id = ? AND status = 'ACTIVE' FOR UPDATE
				""").param(verified.id()).query(Credentials.class).optional();
		if (current.filter(verified::equals).isEmpty()) {
			return Optional.empty();
		}
		var roles = db.sql("""
				SELECT r.code FROM user_roles ur JOIN roles r ON ur.role_id = r.id
				WHERE ur.user_id = ? FOR SHARE OF ur, r
				""").param(verified.id()).query(String.class).list();
		return roles.isEmpty() ? Optional.empty() : Optional.of(new Account(verified.id(), true, Set.copyOf(roles)));
	}
}
