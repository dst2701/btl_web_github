package com.btlwebnhom12.btl_web.service;

import com.btlwebnhom12.btl_web.entity.User;
import com.btlwebnhom12.btl_web.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            return null;
        }
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }

    @Transactional
    public void updateProfile(String username, String fullName, String phone, String newPasswordOrNull) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        user.setFullName(fullName);
        user.setPhone(phone);

        if (newPasswordOrNull != null && !newPasswordOrNull.isBlank()) {
            user.setPassword(newPasswordOrNull);
        }

        userRepository.save(user);
    }
}

