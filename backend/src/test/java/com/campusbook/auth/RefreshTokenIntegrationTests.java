package com.campusbook.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;

import com.campusbook.auth.entity.RefreshToken;
import com.campusbook.auth.repository.RefreshTokenRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class RefreshTokenIntegrationTests {

	@Autowired
	private RefreshTokenRepository tokens;

	@Autowired
	private EntityManager em;

	@Autowired
	private JdbcTemplate jdbc;

	private long userId;
	private byte[] hash;

	@BeforeEach
	void createOwner() throws NoSuchAlgorithmException {
		userId = jdbc.queryForObject("""
				INSERT INTO users(email, password_hash, display_name)
				VALUES ('owner@example.org', 'test-hash', 'A') RETURNING id
				""", Long.class);
		hash = digest("device-1");
	}

	private byte[] digest(String value) throws NoSuchAlgorithmException {
		return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
	}

	@Test
	void persistsIndependentSessionsAndRevocation() throws NoSuchAlgorithmException {
		var expiry = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
		var first = tokens.save(new RefreshToken(userId, hash, expiry));
		var otherHash = digest("device-2");
		tokens.saveAndFlush(new RefreshToken(userId, otherHash, expiry));
		em.clear();

		var loaded = tokens.findByTokenHash(hash).orElseThrow();
		assertThat(loaded.getId()).isNotNull().isEqualTo(first.getId());
		assertThat(loaded.getUserId()).isEqualTo(userId);
		assertThat(loaded.getCreatedAt()).isNotNull().isEqualTo(first.getCreatedAt()).isBefore(expiry);
		assertThat(loaded.getExpiresAt()).isEqualTo(expiry);
		assertThat(loaded.getRevokedAt()).isNull();
		assertThat(tokens.findByTokenHash(digest("unknown"))).isEmpty();

		var revoked = loaded.getCreatedAt().plusSeconds(1);
		loaded.revoke(revoked);
		tokens.flush();
		em.clear();
		assertThat(tokens.findByTokenHash(hash).orElseThrow().getRevokedAt()).isEqualTo(revoked);
		assertThat(tokens.findByTokenHash(otherHash).orElseThrow().getRevokedAt()).isNull();

		jdbc.update("DELETE FROM users WHERE id = ?", userId);
		assertThat(jdbc.queryForObject("SELECT count(*) FROM refresh_tokens WHERE user_id = ?", Long.class, userId))
				.isZero();
	}

	// Mỗi ca chạy trong giao dịch riêng vì PostgreSQL hủy giao dịch khi vi phạm ràng buộc.
	private void insert(long owner, byte[] digest, int lifetime, Integer revokedAfter) {
		jdbc.update("""
				INSERT INTO refresh_tokens(user_id, token_hash, expires_at, revoked_at)
				VALUES (?, ?, CURRENT_TIMESTAMP + ? * interval '1 second',
				              CURRENT_TIMESTAMP + ? * interval '1 second')
				""", owner, digest, lifetime, revokedAfter);
	}

	private void rejects(String state, long owner, byte[] digest, int lifetime, Integer revokedAfter) {
		assertThatThrownBy(() -> insert(owner, digest, lifetime, revokedAfter))
				.isInstanceOf(DataIntegrityViolationException.class)
				.rootCause().isInstanceOfSatisfying(SQLException.class,
						error -> {
							assertThat(error.getSQLState()).isEqualTo(state);
							assertThat(error.getMessage()).doesNotContain(HexFormat.of().formatHex(hash));
						});
	}

	@Test
	void rejectsDuplicateHash() {
		insert(userId, hash, 60, null);
		rejects("23505", userId, hash, 60, null);
	}

	@ParameterizedTest
	@ValueSource(ints = {31, 33})
	void rejectsWrongLength(int length) {
		rejects("23514", userId, new byte[length], 60, null);
	}

	@Test
	void rejectsMissingHash() {
		rejects("23502", userId, null, 60, null);
	}

	@Test
	void rejectsMissingOwner() {
		rejects("23503", -1, hash, 60, null);
	}

	@ParameterizedTest
	@ValueSource(ints = {-1, 0})
	void rejectsNonPositiveLifetime(int seconds) {
		rejects("23514", userId, hash, seconds, null);
	}

	@Test
	void rejectsEarlierRevocation() {
		rejects("23514", userId, hash, 60, -1);
	}

	@Test
	void acceptsImmediateRevocation() {
		insert(userId, hash, 60, 0);
		var token = tokens.findByTokenHash(hash).orElseThrow();
		assertThat(token.getRevokedAt()).isEqualTo(token.getCreatedAt());
	}
}
