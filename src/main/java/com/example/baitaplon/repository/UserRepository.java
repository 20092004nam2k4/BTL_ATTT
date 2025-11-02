package com.example.baitaplon.repository;

import com.example.baitaplon.entity.User; // ✅ Import entity User
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
