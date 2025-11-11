package org.example.ch05.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
public class User implements UserDetails, OAuth2User { // UserDetails를 상속받아 인증 객체로 사용

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false)
    private Long id;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password") // 소셜 로그인 사용 시 password가 없을 수 있으므로 nullable = true (기본값)
    private String password;

    @Column(name = "nickname", unique = true)
    private String nickname;

    @Transient // DB에 저장하지 않음
    private Map<String, Object> attributes;

    @Builder
    public User(String email, String password, String nickname) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
    }

    // 사용자 정보 업데이트 (영상 10:35 참고)
    public User update(String nickname) {
        this.nickname = nickname;
        return this;
    }


    // --- UserDetails 인터페이스의 추상 메서드 구현 --- //

    @Override // 권한 반환
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("user"));
    }

    @Override // 사용자의 고유한 ID(email) 반환
    public String getUsername() {
        return email;
    }

    @Override // 사용자의 password 반환
    public String getPassword() {
        return password;
    }

    @Override // 계정 만료 여부 반환
    public boolean isAccountNonExpired() {
        return true; // true: 만료되지 않음
    }

    @Override // 계정 잠금 여부 반환
    public boolean isAccountNonLocked() {
        return true; // true: 잠금되지 않음
    }

    @Override // 패스워드 만료 여부 반환
    public boolean isCredentialsNonExpired() {
        return true; // true: 만료되지 않음
    }

    @Override // 계정 활성화 여부 반환
    public boolean isEnabled() {
        return true; // true: 활성화됨
    }

    @Override
    public Map<String, Object> getAttributes() {
        return this.attributes;
    }

    @Override
    public String getName() {
        // UserDetails의 getUsername()과 동일하게 email을 반환
        return this.email;
    }

    // attributes를 설정하는 헬퍼 메서드
    public User setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
        return this;
    }
}