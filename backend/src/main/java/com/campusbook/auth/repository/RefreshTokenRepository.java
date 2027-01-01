package com.campusbook.auth.repository;

import java.util.Optional;

import com.campusbook.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

	Optional<RefreshToken> findByTokenHash(byte[] tokenHash);
}
