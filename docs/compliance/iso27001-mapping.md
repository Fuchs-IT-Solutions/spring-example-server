# ISO/IEC 27001:2022 Annex A — Control Mapping

> Stand: 2026-05-15 · Status-Legende: ✅ implementiert · 🚧 in Arbeit · 📋 geplant · ⛔ out of scope (siehe SoA)

ISO 27001:2022 Annex A enthält **93 Controls** in 4 Clustern:
- A.5 — Organizational Controls (37)
- A.6 — People Controls (8)
- A.7 — Physical Controls (14)
- A.8 — Technological Controls (34)

Dieses Mapping fokussiert auf **A.5 (organisatorisch-technisch)** und **A.8 (technisch)** — das, was im Code demonstrierbar ist.

---

## A.5 — Organizational Controls

| Control | Titel | Status | Implementierung / Pointer |
|---------|-------|--------|---------------------------|
| A.5.1 | Policies for information security | 📋 | `docs/compliance/policies/` (Template) |
| A.5.7 | Threat intelligence | 📋 | Dependabot + GitHub Security Advisories |
| A.5.8 | Information security in project management | 📋 | ADRs in `docs/adr/` |
| A.5.10 | Acceptable use of information and assets | ⛔ | Out of scope (Policy-Dokument) |
| A.5.12 | Classification of information | 📋 | Datenklassifizierungs-Schema in `docs/compliance/data-classification.md` |
| A.5.14 | Information transfer | 🚧 | TLS-Enforcement (Phase 3) |
| A.5.15 | Access control | 🚧 | Spring Security RBAC (Phase 1) |
| A.5.16 | Identity management | 🚧 | User-Entity + Registration (Phase 1) |
| A.5.17 | Authentication information | 🚧 | BCrypt/Argon2 + JWT (Phase 1) |
| A.5.18 | Access rights | 🚧 | `@PreAuthorize` + Ownership (Phase 1) |
| A.5.19 | Information security in supplier relationships | 🚧 | Dependabot + SBOM (Phase 4) |
| A.5.23 | Information security for use of cloud services | 📋 | `docs/compliance/cloud-services.md` |
| A.5.24 | Information security incident management planning | 🚧 | `docs/compliance/incident-response-playbook.md` (Phase 5) |
| A.5.25 | Assessment and decision on information security events | 🚧 | AnomalyDetector + AuditLog (Phase 5) |
| A.5.26 | Response to information security incidents | 🚧 | Playbook (Phase 5) |
| A.5.27 | Learning from information security incidents | 📋 | Post-Incident-Review-Template |
| A.5.28 | Collection of evidence | 🚧 | AuditLog append-only (Phase 2) |
| A.5.30 | ICT readiness for business continuity | ⛔ | Out of scope (Infrastruktur) |
| A.5.31 | Legal, statutory, regulatory requirements | 🚧 | NIS2- + GDPR-Mapping (Phase 3+6) |
| A.5.33 | Protection of records | 🚧 | AuditLog + Envers (Phase 2) |
| A.5.34 | Privacy and protection of PII | 🚧 | AES-GCM für Email + GDPR-Endpoints (Phase 3) |

---

## A.8 — Technological Controls

| Control | Titel | Status | Implementierung / Pointer |
|---------|-------|--------|---------------------------|
| A.8.1 | User end point devices | ⛔ | Out of scope |
| A.8.2 | Privileged access rights | 🚧 | ADMIN-Rolle + Method-Security (Phase 1) |
| A.8.3 | Information access restriction | 🚧 | Ownership-Filter im Service (Phase 1) |
| A.8.5 | Secure authentication | 🚧 | JWT RS256 + Brute-Force-Lockout (Phase 1) |
| A.8.6 | Capacity management | 📋 | Actuator-Metriken (Phase 5) |
| A.8.7 | Protection against malware | ⛔ | Out of scope (OS-Level) |
| A.8.8 | Management of technical vulnerabilities | 🚧 | OWASP DC + Trivy in CI (Phase 4) |
| A.8.9 | Configuration management | 🚧 | application.properties versioniert, Secrets via Env (Phase 3) |
| A.8.10 | Information deletion | 🚧 | GDPR-Erase-Endpoint (Phase 3) |
| A.8.11 | Data masking | 🚧 | Logging maskiert PII (Phase 2) |
| A.8.12 | Data leakage prevention | 📋 | Output-Validation, keine Stacktraces in Prod-Responses |
| A.8.13 | Information backup | ⛔ | Out of scope (Infrastruktur) |
| A.8.15 | Logging | 🚧 | JSON-Logs + AuditLog + Envers (Phase 2) |
| A.8.16 | Monitoring activities | 🚧 | Prometheus + AnomalyDetector (Phase 5) |
| A.8.17 | Clock synchronization | ⛔ | Out of scope (OS/Container) |
| A.8.18 | Use of privileged utility programs | ⛔ | Out of scope |
| A.8.20 | Networks security | 🚧 | Rate Limiting + CORS (Phase 1) |
| A.8.21 | Security of network services | 🚧 | Security Headers + HSTS (Phase 1+3) |
| A.8.22 | Segregation of networks | ⛔ | Out of scope (Infrastruktur) |
| A.8.23 | Web filtering | ⛔ | Out of scope |
| A.8.24 | Use of cryptography | 🚧 | TLS 1.3 + AES-GCM + JWT RS256 (Phase 3) |
| A.8.25 | Secure development life cycle | 🚧 | Diese gesamte Repo-Struktur + ADRs |
| A.8.26 | Application security requirements | 🚧 | Spring Validation + DTOs (bestehend) |
| A.8.27 | Secure system architecture and engineering principles | 🚧 | Layered Architecture + Defense-in-Depth |
| A.8.28 | Secure coding | 🚧 | SpotBugs + Semgrep in CI (Phase 4) |
| A.8.29 | Security testing in development and acceptance | 🚧 | Security-Tests (Phase 1–5) |
| A.8.30 | Outsourced development | ⛔ | Out of scope |
| A.8.31 | Separation of development, test and production environments | 🚧 | Spring Profiles |
| A.8.32 | Change management | 🚧 | Git + Conventional Commits + PR-Review |
| A.8.33 | Test information | 🚧 | Keine produktiven Daten in Tests (data.sql synthetisch) |
| A.8.34 | Protection of information systems during audit testing | 📋 | Audit-Read-Only-Rolle (Phase 2) |

---

## Abdeckungs-Statistik

- **A.5:** 18 von 37 demonstrierbar (49 %)
- **A.8:** 24 von 34 demonstrierbar (71 %)
- **A.6 + A.7:** 0 von 22 (rein organisatorisch/physisch)

**Code-demonstrierbarer Anteil:** ~42 von 93 Controls (45 %) — der Rest ist organisatorisch und erfordert ein ISMS, kein Code.

---

## Wie verifiziere ich einen Control?

Jeder ✅-Eintrag muss verlinken auf:
1. **Code-Pointer** — Datei + Zeile
2. **Test** — JUnit-Test, der den Control prüft
3. **ADR** (falls eine relevante Architektur-Entscheidung)

Beispiel (final state nach Phase 1):
```
A.8.5 Secure authentication
  Code:  src/main/java/com/fuchsitsolutions/taskmanager/security/JwtService.java:42
  Test:  src/test/java/com/fuchsitsolutions/taskmanager/security/JwtServiceTest.java
  ADR:   docs/adr/0001-spring-security-jwt.md
```
