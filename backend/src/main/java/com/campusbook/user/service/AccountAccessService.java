package com.campusbook.user.service;

import java.util.Optional;
import java.util.stream.Collectors;

import com.campusbook.user.AccountAccess;
import com.campusbook.user.entity.User;
import com.campusbook.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AccountAccessService implements AccountAccess {

	private final UserRepository users;

	AccountAccessService(UserRepository users) {
		this.users = users;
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
}
