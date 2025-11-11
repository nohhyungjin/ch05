package org.example.ch05.config.oauth;

import lombok.RequiredArgsConstructor;
import org.example.ch05.domain.User;
import org.example.ch05.repository.UserRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;

@RequiredArgsConstructor
@Service
public class OAuth2UserCustomService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 기본 OAuth2UserService를 통해 사용자 정보 로드
        OAuth2User oAuth2User = super.loadUser(userRequest);

        // DB에서 사용자를 찾거나 새로 생성
        User user = saveOrUpdate(oAuth2User);

        user.setAttributes(oAuth2User.getAttributes());

        // Spring Security 컨텍스트에서 사용할 User 객체를 반환
        return user;
    }

    // 사용자 정보(attributes)를 기반으로 User 엔티티를 찾거나 생성(saveOrUpdate)
    private User saveOrUpdate(OAuth2User oAuth2User) {
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name"); // 구글에서는 'name' 속성을 사용

        User user = userRepository.findByEmail(email)
                .map(entity -> entity.update(name)) // 기존 사용자는 이름 업데이트
                .orElse(User.builder() // 없는 사용자는 새로 생성
                        .email(email)
                        .nickname(name) // 'name'을 nickname으로 사용
                        .build());

        return userRepository.save(user);
    }
}