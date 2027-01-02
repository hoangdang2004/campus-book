package com.campusbook.user.repository;

import java.util.Optional;

import com.campusbook.user.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

	record EmailCheck(String normalized, boolean taken) {
	}

	@Query(value = """
			SELECT normalized, EXISTS (SELECT 1 FROM users WHERE email = normalized)
			FROM (SELECT lower(btrim(:email)) AS normalized) input
			""", nativeQuery = true)
	EmailCheck checkEmail(String email);

	@EntityGraph(attributePaths = "assignments.role")
	@Query("select u from User u where u.email = lower(trim(:email))")
	Optional<User> findByEmail(String email);
}
