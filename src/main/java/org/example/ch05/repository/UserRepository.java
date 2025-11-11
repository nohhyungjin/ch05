package org.example.ch05.repository;

import org.example.ch05.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // email로 사용자를 검색하는 메서드
    Optional<User> findByEmail(String email);
}