package org.example.ch05.service;

import lombok.RequiredArgsConstructor;
import org.example.ch05.config.TokenProvider;
import org.example.ch05.domain.User;
import org.springframework.stereotype.Service;

import java.time.Duration;

@RequiredArgsConstructor
@Service
public class TokenService {

    private final TokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final UserService userService;

    // 리프레시 토큰을 기반으로 새로운 액세스 토큰을 생성
    public String createNewAccessToken(String refreshToken) {
        // 1. 리프레시 토큰이 유효한지 검증
        if (!tokenProvider.validToken(refreshToken)) {
            throw new IllegalArgumentException("Unexpected token");
        }

        // 2. 리프레시 토큰으로 사용자 ID를 찾음
        Long userId = refreshTokenService.findByRefreshToken(refreshToken).getUserId();

        // 3. 사용자 ID로 사용자를 찾음
        User user = userService.findById(userId);

        // 4. 새로운 액세스 토큰 생성 (유효기간 2시간)
        return tokenProvider.generateToken(user, Duration.ofHours(2));
    }
}