package com.fuchsitsolutions.taskmanager.model;

import com.fuchsitsolutions.taskmanager.crypto.EncryptedStringConverter;
import com.fuchsitsolutions.taskmanager.model.enums.RoleName;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * User Entity — Identity-Träger für Authentifizierung & Autorisierung.
 * ISO 27001 A.5.16 (Identity Management), A.5.17 (Authentication).
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_username", columnList = "username", unique = true),
        @Index(name = "idx_users_email", columnList = "email", unique = true)
})
@Audited
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 50)
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /**
     * Email — at-rest verschluesselt via AES-256-GCM.
     * Spalte ist groesser dimensioniert, da Base64(IV||Ciphertext) laenger
     * ist als der Klartext. Kein unique-Constraint auf DB-Ebene (gleicher
     * Klartext erzeugt unterschiedliche Cipher-Texte durch zufaelliges IV);
     * Eindeutigkeit wird via Application-Logik (existsByEmail) sichergestellt.
     * Bekannte Showcase-Einschraenkung: existsByEmail ueber verschluesseltes
     * Feld funktioniert nicht ohne deterministischen IV — siehe docs/adr.
     * ISO 27001 A.5.34, A.8.24.
     */
    @NotBlank
    @Email
    @Size(max = 254)
    @Convert(converter = EncryptedStringConverter.class)
    @Column(nullable = false, length = 1024)
    private String email;

    /**
     * BCrypt-Hash (60 chars). NIEMALS in Logs oder Responses ausgeben.
     * Auch nicht in Envers-History (NotAudited).
     * ISO 27001 A.5.17, A.8.24 (Cryptography), A.8.11 (Data Masking).
     */
    @NotBlank
    @NotAudited
    @Column(name = "password_hash", nullable = false, length = 60)
    private String passwordHash;

    @ElementCollection(targetClass = RoleName.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    @Builder.Default
    private Set<RoleName> roles = new HashSet<>();

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    /**
     * Account-Lockout: nach 5 Fehlversuchen wird locked = true gesetzt
     * (siehe BruteForceProtectionService). ISO 27001 A.8.5.
     */
    @Column(nullable = false)
    @Builder.Default
    private boolean locked = false;

    @Column(name = "failed_login_attempts", nullable = false)
    @Builder.Default
    private int failedLoginAttempts = 0;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
