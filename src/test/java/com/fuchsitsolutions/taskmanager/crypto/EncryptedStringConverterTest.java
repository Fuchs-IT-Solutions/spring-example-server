package com.fuchsitsolutions.taskmanager.crypto;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.crypto.spec.SecretKeySpec;
import java.lang.reflect.Field;
import java.security.Key;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AES-256-GCM Roundtrip + IV-Uniqueness.
 * Setzt den statischen Schluessel direkt via Reflection — kein Spring-Context noetig.
 */
class EncryptedStringConverterTest {

    private static final byte[] KEY_32 = new byte[32];

    static {
        for (int i = 0; i < KEY_32.length; i++) {
            KEY_32[i] = (byte) i;
        }
    }

    @BeforeAll
    static void setKey() throws Exception {
        Key key = new SecretKeySpec(KEY_32, "AES");
        Field field = EncryptionKeyProvider.class.getDeclaredField("key");
        field.setAccessible(true);
        field.set(null, key);
    }

    @Test
    void roundtripPreservesValue() {
        EncryptedStringConverter converter = new EncryptedStringConverter();
        String original = "alice@example.local";

        String encrypted = converter.convertToDatabaseColumn(original);
        String decrypted = converter.convertToEntityAttribute(encrypted);

        assertThat(decrypted).isEqualTo(original);
        assertThat(encrypted).isNotEqualTo(original);
    }

    @Test
    void nullStaysNull() {
        EncryptedStringConverter converter = new EncryptedStringConverter();
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    void everyEncryptionUsesUniqueIv() {
        EncryptedStringConverter converter = new EncryptedStringConverter();
        Set<String> ciphertexts = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            ciphertexts.add(converter.convertToDatabaseColumn("same-input"));
        }
        // Mit zufaelligem IV pro Verschluesselung darf KEIN Wert doppelt vorkommen
        assertThat(ciphertexts).hasSize(100);
    }
}
