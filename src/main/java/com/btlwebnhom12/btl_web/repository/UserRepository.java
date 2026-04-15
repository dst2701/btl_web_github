package com.btlwebnhom12.btl_web.repository;

import com.btlwebnhom12.btl_web.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
}

