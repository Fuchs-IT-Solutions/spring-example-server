package com.fuchsitsolutions.taskmanager.dto.response;

import java.util.Set;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        String username,
        Set<String> roles
) {
    public static AuthResponse of(String accessToken,
                                  String refreshToken,
                                  long expiresInSeconds,
                                  String username,
                                  Set<String> roles) {
        return new AuthResponse(accessToken, refreshToken, "Bearer", expiresInSeconds, username, roles);
    }
}
