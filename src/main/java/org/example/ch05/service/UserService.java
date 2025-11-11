package org.example.ch05.service;

import lombok.RequiredArgsConstructor;
import org.example.ch05.domain.User;
import org.example.ch05.dto.AddUserRequest;
import org.example.ch05.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder; // 패스워드 암호화

    // 1. 회원 가입 (영상 57:04 참고)
    public Long save(AddUserRequest dto) {
        User newUser = User.builder()
                .email(dto.getEmail())
                .password(bCryptPasswordEncoder.encode(dto.getPassword())) // 패스워드 암호화
                .build();

        return userRepository.save(newUser).getId();
    }

    // 2. ID로 사용자 조회 (영상 53:15 참고)
    public User findById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
    }
}