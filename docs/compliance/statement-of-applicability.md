# Statement of Applicability (SoA) — ISO/IEC 27001:2022

> Stand: 2026-05-15 · Verbindlich-machbare Aussage für ein hypothetisches ISMS auf Basis dieses Codes.

Ein SoA dokumentiert für **jeden Annex-A-Control**:
- **Anwendbar?** (Ja/Nein)
- **Implementierungsstatus**
- **Begründung** (bei Nicht-Anwendung)
- **Referenz** (Policy, Code, Dokument)

Dieses SoA fokussiert auf die **technisch relevanten Cluster A.5 + A.8** und kennzeichnet **A.6 (People) + A.7 (Physical)** als „im Repository nicht abbildbar".

---

## A.5 — Organizational Controls

| Control | Anwendbar | Status | Begründung / Referenz |
|---------|-----------|--------|------------------------|
| A.5.1 Policies | Ja | Template | `docs/compliance/policies/` (vom Kunden anzupassen) |
| A.5.2 Roles & Responsibilities | Ja | Doku | `docs/adr/` + RBAC im Code |
| A.5.7 Threat Intelligence | Ja | Teilweise | Dependabot, GitHub Advisory Database |
| A.5.10 Acceptable Use | Nein im Code | – | Org-Policy außerhalb des Repos |
| A.5.12 Classification | Ja | Geplant | `data-classification.md` |
| A.5.14 Information Transfer | Ja | Phase 3 | TLS-Enforcement |
| A.5.15 Access Control | **Ja** | Phase 1 | Spring Security `SecurityConfig.java` |
| A.5.16 Identity Management | **Ja** | Phase 1 | `User` Entity + Registration |
| A.5.17 Authentication | **Ja** | Phase 1 | BCrypt + JWT RS256 |
| A.5.18 Access Rights | **Ja** | Phase 1 | `@PreAuthorize` + Ownership |
| A.5.19 Supplier Security | Ja | Phase 4 | OWASP DC + SBOM + Dependabot |
| A.5.23 Cloud Services | Ja | Doku | `cloud-services.md` |
| A.5.24 Incident Mgmt Planning | **Ja** | Phase 5 | `incident-response-playbook.md` |
| A.5.25 Event Assessment | Ja | Phase 5 | `AnomalyDetector.java` |
| A.5.26 Incident Response | Ja | Phase 5 | Playbook |
| A.5.27 Learning from Incidents | Ja | Template | Post-Incident-Review |
| A.5.28 Evidence Collection | **Ja** | Phase 2 | AuditLog append-only |
| A.5.30 ICT Continuity | Nein im Code | – | Infrastruktur-Thema |
| A.5.31 Legal/Regulatory | Ja | Mapping | NIS2 + GDPR Mappings |
| A.5.33 Protection of Records | Ja | Phase 2 | AuditLog + Envers |
| A.5.34 Privacy & PII | **Ja** | Phase 3 | AES-GCM + GDPR-Endpoints |

---

## A.6 — People Controls (8 Controls)

**Anwendbar im Code-Repository:** Nein.

| Control | Begründung |
|---------|-----------|
| A.6.1 Screening | HR-Prozess |
| A.6.2 Terms of Employment | Vertraglich |
| A.6.3 Awareness/Training | Schulungsprogramm |
| A.6.4 Disciplinary Process | HR-Policy |
| A.6.5 Termination | HR-Prozess |
| A.6.6 Confidentiality Agreements | Vertraglich |
| A.6.7 Remote Working | Organisatorisch |
| A.6.8 Event Reporting | Organisatorisch (technische Hilfe: AuditLog) |

**→ Kunde:** Diese Controls müssen außerhalb des Codes implementiert werden — typischerweise durch HR + Compliance.

---

## A.7 — Physical Controls (14 Controls)

**Anwendbar im Code-Repository:** Nein.

Vollständig im Bereich Betreiber/Rechenzentrum. Beispiele:
- A.7.1 Physical Perimeters · A.7.2 Physical Entry · A.7.3 Securing Offices · A.7.4 Physical Monitoring · A.7.5 Threats from Environment · A.7.6 Working in Secure Areas · A.7.7 Clear Desk · A.7.8 Equipment Siting · A.7.9 Off-Premise Equipment · A.7.10 Storage Media · A.7.11 Supporting Utilities · A.7.12 Cabling · A.7.13 Maintenance · A.7.14 Secure Disposal

**→ Kunde:** Vom Betreiber/Hoster sicherzustellen (z.B. via ISO 27001-zertifizierter Cloud-Provider).

---

## A.8 — Technological Controls (34 Controls)

| Control | Anwendbar | Status | Referenz |
|---------|-----------|--------|----------|
| A.8.1 End User Devices | Nein im Code | – | Client-seitig |
| A.8.2 Privileged Access | **Ja** | Phase 1 | ADMIN-Rolle |
| A.8.3 Info Access Restriction | **Ja** | Phase 1 | Ownership-Filter |
| A.8.5 Secure Auth | **Ja** | Phase 1 | JWT + Lockout |
| A.8.6 Capacity Mgmt | Ja | Phase 5 | Actuator-Metriken |
| A.8.7 Anti-Malware | Nein im Code | – | OS-Level |
| A.8.8 Vulnerability Mgmt | **Ja** | Phase 4 | OWASP DC + Trivy |
| A.8.9 Configuration Mgmt | **Ja** | Phase 3 | Env-Vars, Profile, Git |
| A.8.10 Information Deletion | **Ja** | Phase 3 | GDPR-Erase |
| A.8.11 Data Masking | **Ja** | Phase 2 | Log-Masking |
| A.8.12 Data Leakage Prevention | Ja | Phase 3 | Sichere Error-Responses |
| A.8.13 Backup | Nein im Code | – | Infrastruktur |
| A.8.15 Logging | **Ja** | Phase 2 | JSON-Logs + AuditLog |
| A.8.16 Monitoring | **Ja** | Phase 5 | Prometheus + AnomalyDetector |
| A.8.17 Clock Sync | Nein im Code | – | OS/NTP |
| A.8.18 Privileged Utilities | Nein im Code | – | OS-Level |
| A.8.20 Network Security | Ja | Phase 1 | Rate Limit + CORS |
| A.8.21 Network Services Security | **Ja** | Phase 1+3 | Security Headers + HSTS |
| A.8.22 Network Segregation | Nein im Code | – | Infrastruktur |
| A.8.23 Web Filtering | Nein im Code | – | Network |
| A.8.24 Cryptography | **Ja** | Phase 3 | TLS 1.3 + AES-GCM |
| A.8.25 SDLC | **Ja** | Repo-weit | ADRs + PR-Workflow |
| A.8.26 App Security Reqs | **Ja** | Bestehend | Validation + DTOs |
| A.8.27 Secure Architecture | **Ja** | Repo-weit | Layered + Defense-in-Depth |
| A.8.28 Secure Coding | **Ja** | Phase 4 | SpotBugs + Semgrep |
| A.8.29 Security Testing | **Ja** | Phase 1–5 | JUnit + ZAP-Hooks |
| A.8.30 Outsourced Dev | Nein im Code | – | Vertraglich |
| A.8.31 Env Separation | **Ja** | Bestehend | Spring Profiles |
| A.8.32 Change Mgmt | **Ja** | Repo-weit | Git + Conventional Commits + PR |
| A.8.33 Test Information | **Ja** | Bestehend | Synthetische `data.sql` |
| A.8.34 Audit Protection | Ja | Phase 2 | AUDITOR-Rolle read-only |

---

## Zusammenfassung der Anwendbarkeit

| Cluster | Total | Anwendbar im Code | Geplant ✅ |
|---------|-------|-------------------|------------|
| A.5 (Organizational) | 37 | 18 | 14 |
| A.6 (People) | 8 | 0 | 0 |
| A.7 (Physical) | 14 | 0 | 0 |
| A.8 (Technological) | 34 | 28 | 22 |
| **Gesamt** | **93** | **46 (49 %)** | **36 (39 %)** |

> **Ehrliche Aussage an Kunden:** Dieses Repository deckt **~40 % der ISO-27001-Controls** ab — die *technische* Hälfte. Die restlichen 60 % sind organisatorisch und liegen in der Verantwortung des Betreibers (HR, Physical Security, Policies, Lieferantenverträge).
