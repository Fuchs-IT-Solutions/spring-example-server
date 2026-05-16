package com.fuchsitsolutions.taskmanager.crypto;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * AES-256-GCM Schluesselkonfiguration fuer PII-at-rest.
 * <p>
 * <strong>Produktion:</strong> Key aus Vault / KMS / HSM laden, nicht aus
 * properties. ISO 27001 A.5.17, A.8.24.
 *
 * @param keyBase64 Base64-kodierter 32-byte AES-256 Schluessel
 *                  (43 oder 44 chars, je nach Padding).
 */
@ConfigurationProperties(prefix = "app.security.encryption")
public record EncryptionProperties(String keyBase64) {
    public EncryptionProperties {
        if (keyBase64 == null || keyBase64.isBlank()) {
            throw new IllegalArgumentException(
                    "app.security.encryption.key-base64 must be set "
                            + "(Base64 of 32 random bytes for AES-256)");
        }
    }
}
