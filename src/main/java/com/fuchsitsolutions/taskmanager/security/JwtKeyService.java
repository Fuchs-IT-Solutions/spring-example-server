package com.fuchsitsolutions.taskmanager.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

/**
 * Generiert beim Start ein RSA-Schlüsselpaar für JWT-Signierung (Demo).
 * <p>
 * <strong>Produktions-Hinweis:</strong> Keys aus Java KeyStore (PKCS#12),
 * Vault oder HSM laden. Schlüsselrotation alle 90 Tage empfohlen.
 * ISO 27001 A.8.24 (Cryptography), A.5.17 (Authentication Information).
 */
@Slf4j
@Service
public class JwtKeyService {

    private final RSAKey rsaJwk;

    public JwtKeyService(RsaKeyProperties properties) {
        this.rsaJwk = generateRsaKey(properties.keySize());
        log.warn("Generated ephemeral RSA-{} JWK (kid={}). For production use a keystore/HSM.",
                properties.keySize(), rsaJwk.getKeyID());
    }

    public RSAKey rsaJwk() {
        return rsaJwk;
    }

    public RSAPublicKey publicKey() {
        try {
            return rsaJwk.toRSAPublicKey();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to extract public key", e);
        }
    }

    public RSAPrivateKey privateKey() {
        try {
            return rsaJwk.toRSAPrivateKey();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to extract private key", e);
        }
    }

    public JWKSource<SecurityContext> jwkSource() {
        return new ImmutableJWKSet<>(new JWKSet(rsaJwk));
    }

    private static RSAKey generateRsaKey(int keySize) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(keySize);
            KeyPair keyPair = generator.generateKeyPair();
            return new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
                    .privateKey((RSAPrivateKey) keyPair.getPrivate())
                    .keyID(UUID.randomUUID().toString())
                    .build();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("RSA algorithm not available", e);
        }
    }
}
