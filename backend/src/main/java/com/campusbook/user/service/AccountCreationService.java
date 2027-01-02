package com.campusbook.user.service;

import java.util.function.Supplier;

import com.campusbook.user.AccountCreation;
import com.campusbook.user.EmailAlreadyExistsException;
import com.campusbook.user.entity.User;
import com.campusbook.user.repository.RoleRepository;
import com.campusbook.user.repository.UserRepository;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AccountCreationService implements AccountCreation {

	private final UserRepository users;
	private final RoleRepository roles;

	AccountCreationService(UserRepository users, RoleRepository roles) {
		this.users = users;
		this.roles = roles;
	}

	@Override
	@Transactional
	public CreatedAccount create(String email, String displayName, Supplier<String> passwordHash) {
		var check = users.checkEmail(email);
		if (check.taken()) {
			throw new EmailAlreadyExistsException();
		}
		var role = roles.findByCode("USER").orElseThrow(() -> new IllegalStateException("Missing USER role"));
		var user = new User(check.normalized(), passwordHash.get(), displayName);
		user.grant(role);
		try {
			users.saveAndFlush(user);
		}
		catch (DataIntegrityViolationException failure) {
			if (failure.getMostSpecificCause() instanceof PSQLException violation
					&& "23505".equals(violation.getSQLState())
					&& violation.getServerErrorMessage() != null
					&& "uq_users_email".equals(violation.getServerErrorMessage().getConstraint())) {
				throw new EmailAlreadyExistsException();
			}
			throw failure;
		}
		return new CreatedAccount(user.getId(), check.normalized(), role.getCode());
	}
}
