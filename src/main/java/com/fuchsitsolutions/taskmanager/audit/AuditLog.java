package com.fuchsitsolutions.taskmanager.audit;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Append-only Security-AuditLog.
 * <p>
 * Persistiert Authentifizierungs-, Autorisierungs- und Resource-Actions
 * mit Correlation-ID für Cross-System-Korrelation.
 * <p>
 * <strong>Wichtig:</strong> Es gibt absichtlich KEIN Update oder Delete.
 * AuditService schreibt nur neue Zeilen. ISO 27001 A.5.28 (Collection of evidence),
 * A.8.15 (Logging). NIS2 Art. 21(2)(b), (f).
 */
@Entity
@Table(name = "audit_log", indexes = {
        @Index(name = "idx_audit_principal", columnList = "principal"),
        @Index(name = "idx_audit_event_at", columnList = "event_at"),
        @Index(name = "idx_audit_correlation", columnList = "correlation_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(name = "event_at", nullable = false, updatable = false)
    private LocalDateTime eventAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private AuditCategory category;

    @Column(name = "action", nullable = false, length = 100)
    private String action;

    @Column(name = "principal", length = 100)
    private String principal;

    @Column(name = "resource_type", length = 50)
    private String resourceType;

    @Column(name = "resource_id", length = 100)
    private String resourceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "outcome", nullable = false, length = 20)
    private AuditOutcome outcome;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "correlation_id", length = 36)
    private String correlationId;

    @Column(name = "details", length = 2000)
    private String details;

    public enum AuditCategory {
        AUTHENTICATION,
        AUTHORIZATION,
        RESOURCE_ACCESS,
        CONFIGURATION,
        ANOMALY
    }

    public enum AuditOutcome {
        SUCCESS,
        FAILURE,
        DENIED
    }
}
