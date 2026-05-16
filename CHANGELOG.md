# Changelog

Alle nennenswerten Änderungen an diesem Projekt werden in dieser Datei dokumentiert.

Das Format orientiert sich an [Keep a Changelog](https://keepachangelog.com/de/1.1.0/),
und dieses Projekt folgt [Semantic Versioning](https://semver.org/lang/de/).

## [Unreleased]

## [0.1.0] — 2026-05-16 — Initial Showcase Release

Erstes vollständiges NIS2/ISO27001-Showcase-Release. Alle 6 Implementierungs-Phasen
sind enthalten.

### Added — Compliance Documentation (Phase 0)
- `docs/compliance/IMPLEMENTATION_PLAN.md` — 6-Phasen-Plan
- `docs/compliance/iso27001-mapping.md` — alle 93 Annex-A-Controls
- `docs/compliance/nis2-mapping.md` — 10 Mindestmaßnahmen Art. 21
- `docs/compliance/risk-register.md` — 15 dokumentierte Risiken
- `docs/compliance/statement-of-applicability.md` — SoA mit ehrlicher Abgrenzung
- `docs/compliance/incident-response-playbook.md` — 24h/72h/1m-Pflichten

### Added — Spring Security Foundation (Phase 1 + 1b)
- Spring Security 6 + OAuth2 Resource Server + JWT (RS256)
- User-Entity, RBAC (USER/ADMIN/AUDITOR), BCrypt cost=12
- Method-Security mit `@PreAuthorize`
- Task-Ownership-Filter (User sieht nur eigene Tasks)
- Brute-Force-Schutz (5 Versuche → Account-Lockout)
- Rate Limiting (Bucket4j)
- Security Headers (HSTS, CSP, X-Frame-Options=DENY, Permissions-Policy)
- Restriktive CORS-Policy
- DemoDataInitializer mit 4 Demo-Usern
- `AuthIntegrationTest` mit echtem JWT-Flow

### Added — Audit & Tracing (Phase 2)
- Hibernate Envers `@Audited` auf Task, Category, User
- Append-only `AuditLog` Entity + Service + Controller
- Spring Security Event Listener (Login/Failure/AccessDenied)
- CorrelationIdFilter mit `X-Correlation-ID` und MDC-Propagation
- Strukturiertes JSON-Logging via Logback + Logstash-Encoder
- AUDITOR-Rolle für read-only Zugang zu `/api/v1/audit/logs`

### Added — Data Protection (Phase 3)
- AES-256-GCM Attribute-Converter für PII (User.email)
- TLS-Profil mit Demo-Cert-Generierungs-Skript
- GDPR-Endpoints: Export (Art. 15) und Erase mit Pseudonymisierung (Art. 17)
- Secrets via Env-Vars, `.env.example` Template

### Added — CI/CD & Supply Chain (Phase 4a + 4b)
- GitHub Actions CI-Workflow (build + test, JDK 21 Temurin)
- Wöchentlicher Security-Workflow (OWASP DC, SBOM, SpotBugs, Trivy)
- Dependabot für Maven + GitHub Actions
- Multi-Stage Dockerfile mit Distroless + non-root
- CycloneDX SBOM bei jedem Build
- SpotBugs + FindSecBugs als SAST
- `dependency-check-suppressions.xml` Template

### Added — Monitoring (Phase 5)
- Spring Boot Actuator mit gesicherten Endpoints
- Prometheus-Registry mit Custom-Counters für Security-Events
- AnomalyDetector mit Schwellwerten für Brute-Force / Authorization-Probing
- Liveness/Readiness-Probes für K8s

### Added — Release Polishing (Phase 6)
- README-Rewrite (Compliance-fokussiert)
- 4 Architecture Decision Records (ADRs)
- LICENSE (Apache 2.0)
- CONTRIBUTING.md
- `scripts/verify-all.sh` für End-to-End-Smoke-Test
- `docs/demo/curl-examples.md` mit vollständigem Auth-Flow

### Security
- Keine bekannten Schwachstellen zum Release-Zeitpunkt
- Demo-Credentials sind absichtlich vorhersagbar — siehe README-Disclaimer

### Bekannte Einschränkungen
- `existsByEmail` funktioniert nicht über verschlüsselte Spalte
  (siehe [ADR 0003](docs/adr/0003-aes-gcm-for-pii-at-rest.md))
- TLS-Demo-Cert ist self-signed — für Produktion CA-signiert ersetzen
- Demo-RSA-JWT-Keys werden bei jedem Start neu generiert — für Produktion
  Keystore/Vault verwenden
