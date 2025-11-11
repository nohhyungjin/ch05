package org.example.ch05.config;

import lombok.RequiredArgsConstructor;
import org.example.ch05.config.oauth.OAuth2UserCustomService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.boot.autoconfigure.security.servlet.PathRequest.toH2Console;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class WebSecurityConfig {

    private final OAuth2UserCustomService oAuth2UserCustomService;
    private final TokenProvider tokenProvider;

    // 1. 스프링 시큐리티 기능 비활성화 (H2 콘솔 등)
    @Bean
    public WebSecurityCustomizer configure() {
        return (web) -> web.ignoring()
                .requestMatchers(toH2Console())
                .requestMatchers("/static/**");
    }

    // 2. HTTP 요청에 대한 보안 설정
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 폼로그인, HTTP Basic 인증 비활성화
                .formLogin(formLogin -> formLogin.disable())
                .httpBasic(httpBasic -> httpBasic.disable())
                // CSRF 비활성화 (JWT를 사용하므로)
                .csrf(csrf -> csrf.disable())
                // 세션 관리 정책: STATELESS (세션을 사용하지 않음)
                .sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new TokenAuthenticationFilter(tokenProvider),
                        org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)

                // 3. URL별 권한 관리
                .authorizeHttpRequests(auth -> auth
                        // /api/**, /login, /signup 등의 경로는 인증 없이 허용
                        .requestMatchers(
                                "/api/**",
                                "/login",
                                "/signup"
                        ).permitAll()
                        .anyRequest().authenticated() // 그 외의 모든 요청은 인증 필요
                )

                // 4. OAuth2 로그인 설정
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login") // 로그인 페이지
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(oAuth2UserCustomService) // 방금 만든 서비스 등록
                        )
                );

        // WebSecurityConfig에는 아직 JWT 필터를 추가하지 않은 상태입니다.
        // 우선 OAuth2 설정까지만 완료합니다.

        return http.build();
    }

    // 5. 패스워드 인코더 빈 등록
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
}