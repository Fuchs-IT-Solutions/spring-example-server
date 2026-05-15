package com.fuchsitsolutions.taskmanager.security;

import com.fuchsitsolutions.taskmanager.exception.ResourceNotFoundException;
import com.fuchsitsolutions.taskmanager.model.User;
import com.fuchsitsolutions.taskmanager.model.enums.RoleName;
import com.fuchsitsolutions.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Liefert den aktuell authentifizierten User aus dem {@link SecurityContextHolder}.
 * <p>
 * Der JWT-Resource-Server setzt {@code sub} (username) als Principal-Name —
 * wir laden die volle User-Entity per Username-Lookup nach.
 * ISO 27001 A.5.18, A.8.3.
 */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        String username = currentUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    public boolean hasRole(RoleName role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        String required = "ROLE_" + role.name();
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (required.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private static String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("No authenticated user in SecurityContext");
        }
        return auth.getName();
    }
}
