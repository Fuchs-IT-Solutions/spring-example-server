package com.fuchsitsolutions.taskmanager.crypto;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Base64;

/**
 * Stellt den AES-256-Schluessel zur Laufzeit bereit. Singleton —
 * Schluessel wird einmal aus den Properties (oder Env) gelesen.
 * <p>
 * Hinweis: Spring-Beans sind nicht in {@code AttributeConverter}-Instanzen
 * injizierbar, weil Hibernate diese selbst instanziert. Wir loesen das
 * mit einer statischen Brueckenklasse {@link EncryptedStringConverter}.
 */
@Slf4j
@Component
public class EncryptionKeyProvider {

    private static volatile Key key;

    private final EncryptionProperties properties;

    public EncryptionKeyProvider(EncryptionProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    void init() {
        byte[] raw = Base64.getDecoder().decode(properties.keyBase64());
        if (raw.length != 32) {
            throw new IllegalStateException(
                    "AES-256 key must be 32 bytes (got " + raw.length + ")");
        }
        key = new SecretKeySpec(raw, "AES");
        log.info("Encryption key loaded ({} bits)", raw.length * 8);
    }

    /** Static accessor fuer {@link EncryptedStringConverter}. */
    public static Key currentKey() {
        Key k = key;
        if (k == null) {
            throw new IllegalStateException(
                    "EncryptionKeyProvider not initialized — call from inside Spring context");
        }
        return k;
    }
}
