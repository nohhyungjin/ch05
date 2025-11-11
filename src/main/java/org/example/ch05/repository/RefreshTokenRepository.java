package org.example.ch05.repository;

import org.example.ch05.domain.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    // 사용자 ID(userId)로 리프레시 토큰을 찾는 메서드
    Optional<RefreshToken> findByUserId(Long userId);

    // 리프레시 토큰(refreshToken)으로 토큰 객체를 찾는 메서드
    Optional<RefreshToken> findByRefreshToken(String refreshToken);
}