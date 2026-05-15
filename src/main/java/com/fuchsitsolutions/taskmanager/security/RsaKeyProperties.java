package com.fuchsitsolutions.taskmanager.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * RSA-Schlüssel für JWT-Signierung.
 * <p>
 * In Demo-Profilen werden Keys at startup generiert (siehe {@link JwtKeyService}).
 * In Produktion sollten Schlüssel aus einem Keystore / HSM / Vault geladen werden.
 * ISO 27001 A.8.24 (Cryptography), A.8.9 (Configuration Management).
 *
 * @param keySize       RSA-Schlüssellänge in Bits (min. 2048 für PCI/NIS2).
 * @param accessTtlSec  Access-Token Lebensdauer in Sekunden (Default 900 = 15 min).
 * @param refreshTtlSec Refresh-Token Lebensdauer in Sekunden (Default 604800 = 7 Tage).
 * @param issuer        JWT-`iss`-Claim.
 */
@ConfigurationProperties(prefix = "app.security.jwt")
public record RsaKeyProperties(
        int keySize,
        long accessTtlSec,
        long refreshTtlSec,
        String issuer
) {
    public RsaKeyProperties {
        if (keySize < 2048) {
            throw new IllegalArgumentException("RSA key size must be >= 2048 (NIS2 / ISO 27001 A.8.24)");
        }
        if (accessTtlSec <= 0 || refreshTtlSec <= 0) {
            throw new IllegalArgumentException("Token TTLs must be positive");
        }
        if (issuer == null || issuer.isBlank()) {
            throw new IllegalArgumentException("JWT issuer must be configured");
        }
    }
}
