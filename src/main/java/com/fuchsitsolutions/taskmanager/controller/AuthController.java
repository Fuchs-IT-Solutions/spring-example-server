package com.fuchsitsolutions.taskmanager.controller;

import com.fuchsitsolutions.taskmanager.dto.request.LoginRequest;
import com.fuchsitsolutions.taskmanager.dto.request.RefreshRequest;
import com.fuchsitsolutions.taskmanager.dto.request.RegisterRequest;
import com.fuchsitsolutions.taskmanager.dto.response.AuthResponse;
import com.fuchsitsolutions.taskmanager.exception.ResourceNotFoundException;
import com.fuchsitsolutions.taskmanager.model.User;
import com.fuchsitsolutions.taskmanager.repository.UserRepository;
import com.fuchsitsolutions.taskmanager.security.BruteForceProtectionService;
import com.fuchsitsolutions.taskmanager.security.JwtTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

import com.fuchsitsolutions.taskmanager.service.UserService;

/**
 * Auth-Endpoints: register, login, refresh.
 * ISO 27001 A.5.16, A.5.17, A.8.5. NIS2 Art. 21(2)(i), (j).
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final JwtDecoder jwtDecoder;
    private final BruteForceProtectionService bruteForceProtectionService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(tokensFor(user));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));

            User user = userRepository.findByUsername(auth.getName())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "username", "(authenticated)"));
            bruteForceProtectionService.onSuccessfulLogin(user);
            log.info("Login successful: username={}", user.getUsername());
            return ResponseEntity.ok(tokensFor(user));

        } catch (LockedException e) {
            log.warn("Login attempt on locked account: username={}", request.username());
            return ResponseEntity.status(HttpStatus.LOCKED).build();
        } catch (BadCredentialsException e) {
            bruteForceProtectionService.onFailedLogin(request.username());
            log.warn("Bad credentials: username={}", request.username());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        try {
            Jwt jwt = jwtDecoder.decode(request.refreshToken());
            if (!JwtTokenService.isRefreshToken(jwt)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            User user = userRepository.findByUsername(jwt.getSubject())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "username", "(authenticated)"));
            if (!user.isEnabled() || user.isLocked()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            return ResponseEntity.ok(tokensFor(user));
        } catch (JwtException e) {
            log.warn("Refresh token invalid: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    private AuthResponse tokensFor(User user) {
        return AuthResponse.of(
                jwtTokenService.issueAccessToken(user),
                jwtTokenService.issueRefreshToken(user),
                jwtTokenService.accessTtlSeconds(),
                user.getUsername(),
                user.getRoles().stream().map(Enum::name).collect(Collectors.toUnmodifiableSet())
        );
    }
}
