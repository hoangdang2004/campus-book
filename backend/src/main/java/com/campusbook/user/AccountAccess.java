package com.campusbook.user;

import java.util.Optional;
import java.util.Set;

public interface AccountAccess {

	Optional<Account> findByEmail(String email);

	record Account(long id, boolean active, Set<String> roles) {
		public Account {
			roles = Set.copyOf(roles);
		}
	}
}
