package com.campusbook.user;

import java.util.Optional;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface AccountAccess {

	Optional<Account> findByEmail(String email);

	Optional<Account> findActiveById(long id);

	String normalize(String email);

	Optional<Credentials> credentials(String normalizedEmail);

	Optional<Account> lockForLogin(Credentials verified);

	record Credentials(long id, String email, @JsonIgnore String passwordHash) {
		@Override
		public String toString() {
			return "Credentials[redacted]";
		}
	}

	record Account(long id, boolean active, Set<String> roles) {
		public Account {
			roles = Set.copyOf(roles);
		}
	}
}
