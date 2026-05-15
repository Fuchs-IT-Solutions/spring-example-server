package com.fuchsitsolutions.taskmanager.service;

import com.fuchsitsolutions.taskmanager.dto.request.RegisterRequest;
import com.fuchsitsolutions.taskmanager.exception.DuplicateResourceException;
import com.fuchsitsolutions.taskmanager.model.User;
import com.fuchsitsolutions.taskmanager.model.enums.RoleName;
import com.fuchsitsolutions.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("User", "username", request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User", "email", request.email());
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .roles(Set.of(RoleName.USER))
                .enabled(true)
                .locked(false)
                .failedLoginAttempts(0)
                .build();

        User saved = userRepository.save(user);
        log.info("User registered: id={}, username={}", saved.getId(), saved.getUsername());
        return saved;
    }
}
