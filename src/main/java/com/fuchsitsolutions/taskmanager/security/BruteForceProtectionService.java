package com.fuchsitsolutions.taskmanager.security;

import com.fuchsitsolutions.taskmanager.model.User;
import com.fuchsitsolutions.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Brute-Force-Schutz nach ISO 27001 A.8.5 / NIS2 Art. 21(2)(i).
 * <p>
 * Strategie: nach {@link #MAX_FAILED_ATTEMPTS} fehlgeschlagenen Login-Versuchen
 * wird der Account auf {@code locked=true} gesetzt. Erfolgreicher Login setzt
 * den Zähler zurück.
 * <p>
 * Hinweis: Ein produktives System sollte zusätzlich zeitbasiertes Auto-Unlock
 * (z.B. 15 min) implementieren und Captcha/MFA als Stufe einziehen.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BruteForceProtectionService {

    public static final int MAX_FAILED_ATTEMPTS = 5;

    private final UserRepository userRepository;

    @Transactional
    public void onFailedLogin(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                user.setLocked(true);
                log.warn("Account locked after {} failed attempts: username={}", attempts, username);
            } else {
                log.info("Failed login attempt {}/{} for username={}", attempts, MAX_FAILED_ATTEMPTS, username);
            }
            userRepository.save(user);
        });
    }

    @Transactional
    public void onSuccessfulLogin(User user) {
        if (user.getFailedLoginAttempts() > 0 || user.isLocked()) {
            user.setFailedLoginAttempts(0);
            user.setLocked(false);
        }
        user.setLastLoginAt(java.time.LocalDateTime.now());
        userRepository.save(user);
    }
}
