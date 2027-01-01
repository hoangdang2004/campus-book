package com.campusbook.user.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.Generated;

@Entity
@Table(name = "users")
public class User {

	public enum Status { ACTIVE, LOCKED }

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 254)
	private String email;

	@JsonIgnore
	@Column(name = "password_hash", nullable = false, length = 100)
	private String passwordHash;

	@Column(name = "display_name", nullable = false, length = 100)
	private String displayName;

	@Column(name = "university_id")
	private Long universityId;

	@Column(name = "major_id")
	private Long majorId;

	@Generated
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private Status status;

	@Generated
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Generated
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@OneToMany(mappedBy = "user", cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
	private List<UserRole> assignments = new ArrayList<>();

	protected User() {
	}

	public User(String normalizedEmail, String passwordHash, String displayName) {
		this.email = normalizedEmail;
		this.passwordHash = passwordHash;
		this.displayName = displayName;
	}

	public void grant(Role role) {
		if (assignments.stream().noneMatch(a -> a.getRole().getCode().equals(role.getCode()))) {
			assignments.add(new UserRole(this, role));
		}
	}

	public List<UserRole> getAssignments() {
		return List.copyOf(assignments);
	}

	public Long getId() {
		return id;
	}

	public Status getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
