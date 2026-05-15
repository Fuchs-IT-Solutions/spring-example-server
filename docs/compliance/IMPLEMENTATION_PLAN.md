# NIS2 & ISO27001 Compliance — Implementation Plan

> **Ziel:** Diesen Spring-Boot-Server als öffentlich zugängliches Showcase für **NIS2-konforme** und **ISO 27001:2022 Annex A**-orientierte Architektur ausbauen.
>
> **Disclaimer:** Compliance ist ein Prozess, kein Software-Feature. Dieser Code demonstriert die **technisch implementierbaren** Controls. Organisatorische Controls (HR, Physical Security, Supplier Management) sind im [Statement of Applicability](./statement-of-applicability.md) als „out of scope for this repository" gekennzeichnet.

---

## Scope & Nicht-Ziele

### In Scope
- Technische Controls aus ISO 27001:2022 Annex A (insb. Cluster „Technological Controls" 8.x)
- NIS2-Art. 21 (2) — Mindestmaßnahmen für Cybersicherheits-Risikomanagement
- Demonstrierbare Sicherheits-Architektur auf Code-Level
- CI/CD Supply-Chain-Sicherheit
- Dokumentations-Templates (Risk Register, SoA, Incident Playbook)

### Out of Scope (im Code nicht demonstrierbar)
- Organisatorische Controls (Policies, HR-Screening, Awareness-Training)
- Physische Sicherheit (Rechenzentrum, Asset-Inventory hardware-seitig)
- Lieferanten-Management auf Vertragsebene
- Business-Continuity-Tests (DR-Drills)
- Formale Zertifizierung (erfordert externes Audit)

---

## Phasen-Übersicht

| Phase | Thema | Geschätzter Aufwand | NIS2-Art. 21 | ISO 27001 Cluster |
|-------|-------|---------------------|--------------|-------------------|
| 0 | Compliance-Doku-Gerüst | 1–2 h | – | A.5 (Organizational) |
| 1 | Spring Security Foundation | 4–6 h | (a), (i) | A.5.15–A.5.18, A.8.2–A.8.5 |
| 2 | Audit Logging & Tracing | 3–4 h | (b), (f) | A.8.15–A.8.16 |
| 3 | Data Protection | 3–4 h | (h), (j) | A.5.34, A.8.24, A.8.11 |
| 4 | Supply Chain & CI/CD | 2–3 h | (d) | A.5.19–A.5.23, A.8.30 |
| 5 | Monitoring & Incident Response | 2–3 h | (b), (c) | A.5.24–A.5.27 |
| 6 | Public-Release Polishing | 2 h | – | – |

**Gesamt:** ~20 h gut investierter Showcase-Aufbau.

---

## Phase 1 — Spring Security Foundation

**Ziel:** Authentifizierung, Autorisierung, Härtung der HTTP-Schicht.

### Lieferobjekte
- `pom.xml`: spring-boot-starter-security, spring-boot-starter-oauth2-resource-server, bucket4j, spring-security-test
- `config/SecurityConfig.java` — SecurityFilterChain, JWT-Auth, CSRF-Strategie
- `config/PasswordConfig.java` — BCrypt PasswordEncoder
- `config/RateLimitConfig.java` + `RateLimitFilter.java` — Bucket4j pro IP/User
- `config/CorsConfig.java` — restriktive CORS-Policy
- `model/User.java`, `model/Role.java`, `model/enums/RoleName.java` (USER, ADMIN, AUDITOR)
- `repository/UserRepository.java`
- `service/UserService.java` (registration, password hashing)
- `controller/AuthController.java` — /api/v1/auth/login, /register, /refresh
- `security/JwtService.java` (issue + validate)
- `security/JwtAuthenticationFilter.java`
- `model/Task.java`: neue Spalte `owner` (User) → Ownership-Check
- `@PreAuthorize`-Annotationen auf Service-Methoden
- Globaler Method-Security: `@EnableMethodSecurity(prePostEnabled = true)`
- Tests: SecurityConfigTest, JwtServiceTest, AuthControllerTest, Ownership-Test

### Sicherheits-Features im Detail
- **Passwort-Hash:** Argon2id (preferred) oder BCrypt (cost ≥ 12)
- **JWT:** RS256, kurze Access-Token (15 min) + Refresh-Token (7 d) in HttpOnly-Cookie
- **Security Headers:** HSTS, X-Frame-Options=DENY, X-Content-Type-Options=nosniff, Referrer-Policy, Permissions-Policy, strikte CSP
- **CSRF:** für state-changing Endpoints, ausgenommen JWT-authenticated APIs (stateless)
- **Rate Limiting:** 100 req/min/IP global, 5 req/min für /auth/login (Brute-Force-Schutz)
- **Brute-Force-Lockout:** nach 5 Fehlversuchen → 15 min Sperre (im AuditLog erfasst)
- **CORS:** Whitelist aus `application.properties`

### Akzeptanzkriterien
- [ ] Alle bisherigen Endpoints erfordern `Authorization: Bearer <jwt>`
- [ ] `/api/v1/auth/register` + `/login` öffentlich
- [ ] Tasks/Categories nur vom Owner oder ADMIN les-/schreibbar
- [ ] Rate-Limit-Antwort 429 mit `Retry-After`
- [ ] Security Headers in jeder Response

---

## Phase 2 — Audit Logging & Tracing

**Ziel:** Nachvollziehbarkeit aller sicherheitsrelevanten Aktionen (NIS2 verlangt Detection & Logging).

### Lieferobjekte
- `pom.xml`: hibernate-envers, micrometer-tracing-bridge-otel, logstash-logback-encoder
- `model/Task.java`, `model/Category.java`, `model/User.java`: `@Audited` (Envers)
- `audit/AuditLog.java` — Entity (timestamp, principal, action, resource, result, ipAddress, userAgent, correlationId)
- `audit/AuditLogRepository.java`
- `audit/AuditEventPublisher.java` — Spring ApplicationEventPublisher
- `audit/AuditEventListener.java` — schreibt in DB + JSON-Log
- Spring Security Event Listener (AuthenticationSuccessEvent, AbstractAuthenticationFailureEvent, AuthorizationDeniedEvent)
- `filter/CorrelationIdFilter.java` — generiert/propagiert `X-Correlation-ID`
- `logback-spring.xml` — JSON-Encoding für strukturiertes Logging
- `controller/AuditController.java` — `/api/v1/audit/logs` nur für AUDITOR-Rolle
- Tests: AuditLog wird bei Login/Failed-Login/CRUD/AccessDenied geschrieben

### Akzeptanzkriterien
- [ ] Jede Auth-Aktion erzeugt AuditLog-Eintrag
- [ ] AuditLog ist append-only (kein UPDATE/DELETE in Service)
- [ ] Envers-History für Tasks ist via REST abrufbar (für AUDITOR)
- [ ] Logs enthalten Correlation-ID + maskieren PII (Passwörter, Tokens)

---

## Phase 3 — Data Protection

**Ziel:** Vertraulichkeit & Integrität der Daten in Transit & at Rest.

### Lieferobjekte
- `application.properties`: `server.ssl.*` Properties (mit selbst-signiertem Demo-Cert), `server.http2.enabled=true`, `server.forward-headers-strategy=framework`
- `crypto/AesGcmAttributeConverter.java` — `AttributeConverter<String, String>` mit AES-256-GCM
- `model/User.java`: PII-Felder (Email) mit `@Convert(converter = AesGcmAttributeConverter.class)`
- `crypto/KeyProvider.java` — Schlüsselmanagement (env var oder Vault-Hook)
- `controller/GdprController.java` — `/api/v1/gdpr/export`, `/api/v1/gdpr/erase` (Right-to-Erasure)
- `application.properties` — alle Secrets via `${ENV_VAR}`-Pattern
- `.env.example` — Template
- README: Demo-Cert-Erzeugung dokumentiert
- Tests: AesGcmAttributeConverterTest (roundtrip, IV uniqueness)

### Akzeptanzkriterien
- [ ] HTTP-Requests werden auf HTTPS geredirected
- [ ] User-Email ist in DB verschlüsselt (sichtbar via H2-Console)
- [ ] Keine Secrets in application.properties
- [ ] GDPR-Export liefert vollständige User-Daten als JSON
- [ ] GDPR-Erase pseudonymisiert User (DSGVO-konform, Audit bleibt erhalten)

---

## Phase 4 — Supply Chain & CI/CD Security

**Ziel:** NIS2-Art. 21 (2)(d) — Lieferketten-Sicherheit, ISO 27001 A.5.19/A.8.30.

### Lieferobjekte
- `.github/workflows/ci.yml` — build + test
- `.github/workflows/security.yml` — Dependency-Check, Trivy, Semgrep
- `pom.xml`: org.owasp:dependency-check-maven, org.cyclonedx:cyclonedx-maven-plugin, com.github.spotbugs:spotbugs-maven-plugin, find-sec-bugs
- `.github/dependabot.yml` — wöchentlicher Maven-Update-Check
- `Dockerfile` — Multi-stage, distroless base, non-root user, HEALTHCHECK
- `.dockerignore`
- `docs/compliance/sbom-policy.md` — wie/wann SBOM generiert wird
- `SECURITY.md` — Vulnerability-Disclosure-Policy

### Akzeptanzkriterien
- [ ] CI scheitert bei CVSS ≥ 7 in Dependencies
- [ ] SBOM (CycloneDX JSON) wird bei jedem Build erzeugt
- [ ] Docker-Image läuft als non-root
- [ ] Trivy-Scan in CI ist green

---

## Phase 5 — Monitoring & Incident Response

**Ziel:** Detection & Response (NIS2-Art. 21 (2)(b), Meldepflicht 24h/72h/1m).

### Lieferobjekte
- `pom.xml`: spring-boot-starter-actuator, micrometer-registry-prometheus
- `application.properties`: Actuator-Endpoints (nur health + info anonym, alles andere ADMIN)
- `monitoring/SecurityMetrics.java` — Custom Micrometer Counters (failed_logins_total, access_denied_total)
- `docs/compliance/incident-response-playbook.md` — 24h Early Warning, 72h Incident Notification, 1m Final Report (NIS2)
- `monitoring/AnomalyDetector.java` — Schwellenwerte (z.B. >10 failed logins/min → Alert-Log)

### Akzeptanzkriterien
- [ ] `/actuator/health` öffentlich (Liveness/Readiness getrennt)
- [ ] `/actuator/prometheus` nur für ADMIN
- [ ] Security-Metriken im Prometheus-Format exportiert
- [ ] Playbook dokumentiert konkrete Eskalationspfade

---

## Phase 6 — Public-Release Polishing

**Ziel:** Repository als Vertriebs-Asset.

### Lieferobjekte
- `README.md` — neu, Compliance-fokussiert, mit Architektur-Diagramm
- `docs/compliance/iso27001-mapping.md` — vollständig befüllt
- `docs/compliance/nis2-mapping.md` — vollständig befüllt
- `docs/adr/0001-spring-security-jwt.md`, `0002-envers-vs-custom-audit.md`, `0003-aes-gcm-for-pii.md`, …
- `LICENSE` (Apache 2.0)
- `CONTRIBUTING.md`
- `CHANGELOG.md`
- `docs/demo/curl-examples.md` — End-to-End-Flow mit Auth

---

## Branch-Strategie

- `main` — stable, demo-ready
- `feature/phase-1-security` … `feature/phase-6-release`
- Jede Phase als eigene PR mit `code-reviewer` + `security-reviewer` Agenten
- Commits konventionell: `feat(security):`, `feat(audit):`, `docs(compliance):`

---

## Erfolgs-Kriterien für Kunden-Showcase

1. **Ehrlich:** SoA listet auch nicht-abgedeckte Controls auf.
2. **Auditierbar:** Jeder Control hat einen Code-Pointer (Datei:Zeile).
3. **Reproduzierbar:** `docker compose up` startet alles inkl. Keycloak + PostgreSQL.
4. **Demonstrierbar:** Eine Folge von 5 `curl`-Befehlen zeigt Auth + Audit + Rate-Limit + GDPR.
5. **Wartbar:** Tests > 80 % Coverage, CI green, Dependabot aktiv.
