package com.campusbook.user;

import java.sql.SQLException;
import java.util.Set;

import com.campusbook.user.entity.User;
import com.campusbook.user.repository.RoleRepository;
import com.campusbook.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class AccountIntegrationTests {

	@Autowired
	private UserRepository users;

	@Autowired
	private RoleRepository roles;

	@Autowired
	private AccountAccess accounts;

	@Autowired
	private EntityManager em;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void readsAssignmentsAndDefaultsFromPostgres() {
		var user = new User("student@example.com", "test-hash", "Sinh viên");
		user.grant(roles.findByCode("USER").orElseThrow());
		user.grant(roles.findByCode("ADMIN").orElseThrow());
		user.grant(roles.findByCode("USER").orElseThrow());
		users.saveAndFlush(user);
		assertThat(user.getCreatedAt()).isNotNull().isEqualTo(user.getUpdatedAt());
		assertThat(user.getStatus()).isEqualTo(User.Status.ACTIVE);
		em.clear();

		var loaded = users.findById(user.getId()).orElseThrow();
		assertThat(loaded.getAssignments()).hasSize(2).allSatisfy(a -> assertThat(a.getCreatedAt()).isNotNull());
		em.clear();
		var expected = new AccountAccess.Account(user.getId(), true, Set.of("USER", "ADMIN"));
		for (String email : Set.of("student@example.com", "STUDENT@EXAMPLE.COM", "  Student@Example.com  ")) {
			assertThat(accounts.findByEmail(email)).contains(expected);
		}
	}

	@Test
	void reportsLockedAccountAndMissingValues() {
		var user = users.saveAndFlush(new User("locked@example.org", "test-hash", "A"));
		jdbc.update("UPDATE users SET status = 'LOCKED' WHERE id = ?", user.getId());
		em.clear();
		assertThat(accounts.findByEmail("locked@example.org").orElseThrow().active()).isFalse();
		assertThat(accounts.findByEmail("missing@example.org")).isEmpty();
		assertThat(roles.findByCode("UNKNOWN")).isEmpty();
	}

	@Test
	void deletingOneAccountPreservesSharedRole() {
		var role = roles.findByCode("USER").orElseThrow();
		var first = new User("first@example.org", "test-hash", "A");
		var second = new User("second@example.org", "test-hash", "B");
		first.grant(role);
		second.grant(role);
		users.save(first);
		users.saveAndFlush(second);
		users.delete(first);
		users.flush();
		em.clear();
		assertThat(users.findById(first.getId())).isEmpty();
		assertThat(roles.findByCode("USER")).isPresent();
		assertThat(accounts.findByEmail("second@example.org").orElseThrow().roles()).containsExactly("USER");
	}

	@Test
	void rejectsDuplicateNormalizedEmail() {
		users.saveAndFlush(new User("duplicate@example.org", "test-hash", "A"));
		assertThatThrownBy(() -> jdbc.update("""
				INSERT INTO users(email, password_hash, display_name) VALUES (lower(btrim(?)), 'test-hash', 'B')
				""", " Duplicate@Example.org "))
				.isInstanceOf(DataIntegrityViolationException.class)
				.rootCause().isInstanceOfSatisfying(SQLException.class,
						error -> assertThat(error.getSQLState()).isEqualTo("23505"));
	}
}
