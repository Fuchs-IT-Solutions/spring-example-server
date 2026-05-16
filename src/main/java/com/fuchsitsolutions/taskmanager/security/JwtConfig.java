package com.fuchsitsolutions.taskmanager.security;

import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Stellt JwtEncoder / JwtDecoder als Spring Beans bereit (RS256).
 */
@Configuration
@EnableConfigurationProperties({RsaKeyProperties.class,
        com.fuchsitsolutions.taskmanager.crypto.EncryptionProperties.class})
public class JwtConfig {

    @Bean
    public JwtEncoder jwtEncoder(JwtKeyService keyService) {
        JWKSource<SecurityContext> jwkSource = keyService.jwkSource();
        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    public JwtDecoder jwtDecoder(JwtKeyService keyService) {
        return NimbusJwtDecoder.withPublicKey(keyService.publicKey()).build();
    }
}
