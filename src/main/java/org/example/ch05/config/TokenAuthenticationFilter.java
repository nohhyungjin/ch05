package org.example.ch05.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.ch05.config.TokenProvider; // TokenProvider 임포트
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private final TokenProvider tokenProvider;
    private final static String HEADER_AUTHORIZATION = "Authorization";
    private final static String TOKEN_PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // 1. 요청 헤더에서 'Authorization' 키 값 조회
        String authorizationHeader = request.getHeader(HEADER_AUTHORIZATION);

        // 2. 헤더에서 'Bearer ' 접두사 제거하고 토큰 추출
        String token = getAccessToken(authorizationHeader);

        // 3. 토큰 유효성 검사
        if (token != null && tokenProvider.validToken(token)) {
            // 4. 토큰이 유효하면 인증 정보(Authentication) 객체 생성
            Authentication authentication = tokenProvider.getAuthentication(token);

            // 5. SecurityContext에 인증 정보 저장
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    // 헤더에서 'Bearer ' 접두사를 제거하고 토큰만 반환
    private String getAccessToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith(TOKEN_PREFIX)) {
            return authorizationHeader.substring(TOKEN_PREFIX.length());
        }
        return null;
    }
}