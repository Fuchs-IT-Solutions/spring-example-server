# Risk Register

> Stand: 2026-05-15 · Template für Kunden — anpassen an eigenen Kontext.
> Bewertung: Wahrscheinlichkeit (1–5) × Auswirkung (1–5) = Risk Score (1–25)

## Bewertungsmatrix

| Score | Stufe | Aktion |
|-------|-------|--------|
| 1–4 | Niedrig | Akzeptieren |
| 5–9 | Mittel | Mitigieren |
| 10–15 | Hoch | Priorität, Mitigation erforderlich |
| 16–25 | Kritisch | Sofortmaßnahme, Eskalation an Leitungsebene |

---

## Identifizierte Risiken

| ID | Risiko | Bedrohung | Wahrsch. | Auswirkung | Score | Mitigation | Status | Owner |
|----|--------|-----------|----------|------------|-------|------------|--------|-------|
| R-01 | Unautorisierter Zugriff auf Task-Daten | Schwache/fehlende Auth | 4 | 4 | 16 | Spring Security + JWT + RBAC (Phase 1) | 🚧 | Dev-Team |
| R-02 | Brute-Force-Angriff auf Login | Schwache Rate-Limits | 4 | 3 | 12 | Bucket4j + Account-Lockout + AuditLog (Phase 1) | 🚧 | Dev-Team |
| R-03 | Abhandenkommen von PII in DB-Dumps | Klartext-Speicherung | 3 | 5 | 15 | AES-256-GCM Attribute Converter (Phase 3) | 📋 | Dev-Team |
| R-04 | Man-in-the-Middle auf API-Traffic | Unverschlüsselter HTTP | 3 | 5 | 15 | TLS 1.3 enforced + HSTS (Phase 3) | 📋 | Ops |
| R-05 | Bekannte CVE in Dependency unentdeckt | Fehlender Scan | 4 | 4 | 16 | OWASP DC + Dependabot + Trivy (Phase 4) | 📋 | Dev-Team |
| R-06 | Supply-Chain-Kompromittierung | Vergiftetes Maven-Artefakt | 2 | 5 | 10 | SBOM + Checksum-Verification + pinned versions | 📋 | Dev-Team |
| R-07 | Insider-Missbrauch ohne Nachverfolgbarkeit | Fehlendes Audit-Log | 2 | 5 | 10 | Append-only AuditLog + Envers (Phase 2) | 🚧 | Compliance |
| R-08 | Sicherheitsvorfall ohne Meldung (NIS2 24h) | Fehlende Detection | 3 | 5 | 15 | AnomalyDetector + Incident-Playbook (Phase 5) | 📋 | Compliance |
| R-09 | Account-Lockout-DoS (Angreifer sperrt User) | Lockout ohne Captcha | 3 | 2 | 6 | Sliding-Window-Lockout pro IP+User, Captcha-Hook | 📋 | Dev-Team |
| R-10 | Geheime Daten im Git-Verlauf | Versehentlich committed Secret | 3 | 4 | 12 | git-secrets / gitleaks in CI + Pre-Commit-Hook | 📋 | Dev-Team |
| R-11 | XSS via gespeicherte Task-Description | Fehlende Output-Encoding | 2 | 3 | 6 | DTO-Encoding + CSP-Header | 🚧 | Dev-Team |
| R-12 | SQL Injection | String-Konkatenation in Queries | 1 | 5 | 5 | JPA + Prepared Statements (bereits) | ✅ | – |
| R-13 | CSRF auf state-changing Endpoints | Cookie-Auth ohne CSRF-Token | 2 | 3 | 6 | Spring Security CSRF (sofern Cookie-Auth aktiv) | 🚧 | Dev-Team |
| R-14 | Daten-Exfiltration via verbose Errors | Stacktrace in Response | 3 | 3 | 9 | GlobalExceptionHandler maskiert (Phase 3) | 🚧 | Dev-Team |
| R-15 | Compliance-Audit ohne Evidenz | Keine Records | 2 | 5 | 10 | ISO/NIS2-Mapping + ADRs + AuditLog | 🚧 | Compliance |

---

## Risiko-Cluster

### Cluster „Authentifizierung & Autorisierung" — Phase 1
R-01, R-02, R-09 → Spring Security Foundation

### Cluster „Kryptographie & Datenschutz" — Phase 3
R-03, R-04, R-10 → TLS + AES-GCM + Secret-Management

### Cluster „Supply Chain" — Phase 4
R-05, R-06 → CI/CD-Sicherheit

### Cluster „Nachvollziehbarkeit" — Phase 2+5
R-07, R-08, R-15 → AuditLog + Incident Response

### Cluster „Application Security" — laufend
R-11, R-12, R-13, R-14 → SAST, Code-Review, Defense-in-Depth

---

## Review-Zyklus

- **Quartalsweise** durch Compliance Officer
- **Ad-hoc** bei jedem Incident
- **Vor jeder Release** durch Dev-Lead
- **Jährlich** Management-Review (NIS2 Art. 20)
