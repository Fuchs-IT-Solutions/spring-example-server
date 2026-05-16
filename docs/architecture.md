# Architecture Overview

## Hochlevel-Komponenten

```mermaid
flowchart LR
    Client[Client / curl / SPA] -->|HTTPS + Bearer JWT| Proxy[Reverse Proxy / Ingress]
    Proxy --> App[Spring Boot Application]
    App -->|JPA| DB[(PostgreSQL / H2)]
    App -->|/actuator/prometheus| Prom[Prometheus]
    App -->|JSON-stdout| Log[Log Aggregator / ELK / Loki]
    Audit[AUDITOR Dashboard] -->|/api/v1/audit/logs| App
```

## Filter-Chain-Reihenfolge

```mermaid
sequenceDiagram
    participant C as Client
    participant CID as CorrelationIdFilter<br/>(HIGHEST_PRECEDENCE)
    participant RL as RateLimitFilter
    participant Sec as SecurityFilterChain<br/>JWT validate
    participant MS as Method Security<br/>@PreAuthorize
    participant Ctrl as Controller
    participant Svc as Service<br/>Ownership-Filter

    C->>CID: Request mit X-Correlation-ID?
    CID->>RL: MDC.put(correlationId)
    RL->>Sec: Bucket check (5/min auth, 100/min sonst)
    Sec->>MS: JWT decode + Authority-Mapping
    MS->>Ctrl: hasRole / isAuthenticated check
    Ctrl->>Svc: Business call
    Svc->>Svc: Owner-Check via CurrentUserService
    Svc-->>Ctrl: Response oder ResourceNotFoundException
    Ctrl-->>C: Response + X-Correlation-ID
```

## Audit-Stack

```mermaid
flowchart TB
    Event1[Login Success/Failure] --> EL[AuditEventListener]
    Event2[AccessDenied] --> EL
    Event3[Resource CRUD] --> Svc[Service Methods]
    Svc -->|Hibernate Envers| AUD[Task_AUD / Category_AUD / User_AUD]
    Svc -->|optional| AS[AuditService.record]
    EL --> AS
    AS --> AL[(AuditLog)]
    GDPR[GdprController] --> AS
    AnomalyDet[AnomalyDetector @Scheduled] --> AL
    AnomalyDet -->|on threshold| AS

    Auditor[AUDITOR / ADMIN] -->|GET /api/v1/audit/logs| AL
```

## Sicherheits-Komponenten-Map

| Pfad | Komponente | Verantwortung | ISO Annex A |
|------|-----------|--------------|-------------|
| `security/SecurityConfig.java` | SecurityFilterChain | Auth-Filter-Konfiguration | A.5.15, A.8.21 |
| `security/JwtKeyService.java` | RSA-Keypair | Token-Signing | A.5.17, A.8.24 |
| `security/JwtTokenService.java` | JWT Encode | Access/Refresh-Tokens | A.5.17, A.8.5 |
| `security/RateLimitFilter.java` | Bucket4j | Brute-Force / DoS-Schutz | A.8.20, A.8.5 |
| `security/BruteForceProtectionService.java` | Account-Lockout | 5 Versuche → locked | A.8.5 |
| `security/CurrentUserService.java` | SecurityContext lookup | User aus JWT laden | A.5.18 |
| `security/DemoDataInitializer.java` | CommandLineRunner | Demo-User + Tasks (idempotent) | A.8.33 |
| `crypto/EncryptedStringConverter.java` | AES-GCM | PII-at-Rest | A.5.34, A.8.24 |
| `crypto/EncryptionKeyProvider.java` | Key-Source | Env-Var → Singleton-Key | A.5.17 |
| `audit/AuditLog.java` | Entity (append-only) | Security-Trail | A.5.28, A.8.15 |
| `audit/AuditEventListener.java` | Spring Event Bridge | Auth-Events → AuditLog | A.8.15, A.8.16 |
| `audit/CorrelationIdFilter.java` | MDC + Header | Request-Tracing | A.8.15 |
| `monitoring/SecurityMetrics.java` | Micrometer Counters | Prometheus-Export | A.8.16 |
| `monitoring/AnomalyDetector.java` | @Scheduled | Schwellwert-Alarme | A.5.25, A.8.16 |

## Datenmodell

```mermaid
erDiagram
    USER ||--o{ TASK : owns
    CATEGORY ||--o{ TASK : has
    USER {
        Long id PK
        String username UK
        String email "encrypted AES-GCM"
        String passwordHash "BCrypt"
        Set roles "USER/ADMIN/AUDITOR"
        boolean enabled
        boolean locked
        int failedLoginAttempts
    }
    TASK {
        Long id PK
        String title
        String description
        Enum status
        LocalDate dueDate
        Long owner_id FK
        Long category_id FK
    }
    CATEGORY {
        Long id PK
        String name UK
        String description
    }
    AUDITLOG {
        Long id PK
        LocalDateTime eventAt
        Enum category
        String action
        String principal
        Enum outcome
        String correlationId
    }
```

Envers erzeugt zusätzlich `tasks_aud`, `categories_aud`, `users_aud` und `revinfo`.
