package com.fuchsitsolutions.taskmanager.security;

import com.fuchsitsolutions.taskmanager.model.User;
import com.fuchsitsolutions.taskmanager.model.enums.RoleName;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Erzeugt Access- und Refresh-Tokens (RS256).
 * <p>
 * Access-Token enthält: sub (username), uid, roles[], scope, iat, exp, iss, jti.
 * Refresh-Token ist ein opaque-style JWT mit eigenem typ-Claim.
 * ISO 27001 A.5.17, A.8.5.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtTokenService {

    private static final String CLAIM_ROLES = "roles";
    private static final String CLAIM_TYPE = "typ";
    private static final String CLAIM_USER_ID = "uid";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    private final JwtEncoder jwtEncoder;
    private final RsaKeyProperties properties;

    public String issueAccessToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(properties.accessTtlSec()))
                .subject(user.getUsername())
                .id(UUID.randomUUID().toString())
                .claim(CLAIM_USER_ID, user.getId())
                .claim(CLAIM_ROLES, mapRoles(user.getRoles()))
                .claim(CLAIM_TYPE, TYPE_ACCESS)
                .build();

        return encode(claims);
    }

    public String issueRefreshToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(properties.refreshTtlSec()))
                .subject(user.getUsername())
                .id(UUID.randomUUID().toString())
                .claim(CLAIM_USER_ID, user.getId())
                .claim(CLAIM_TYPE, TYPE_REFRESH)
                .build();

        return encode(claims);
    }

    public long accessTtlSeconds() {
        return properties.accessTtlSec();
    }

    public long refreshTtlSeconds() {
        return properties.refreshTtlSec();
    }

    public static boolean isRefreshToken(org.springframework.security.oauth2.jwt.Jwt jwt) {
        return TYPE_REFRESH.equals(jwt.getClaimAsString(CLAIM_TYPE));
    }

    private String encode(JwtClaimsSet claims) {
        JwsHeader header = JwsHeader.with(() -> "RS256").build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private static Set<String> mapRoles(Set<RoleName> roles) {
        return roles.stream().map(Enum::name).collect(Collectors.toUnmodifiableSet());
    }
}
