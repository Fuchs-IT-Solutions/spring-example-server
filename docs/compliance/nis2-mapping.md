# NIS2 — Mapping zu Art. 21 (2) Mindestmaßnahmen

> **NIS2 (Richtlinie EU 2022/2555)** ist seit **17. Oktober 2024** in nationales Recht umzusetzen.
> In Deutschland: NIS-2-Umsetzungs- und Cybersicherheitsstärkungsgesetz (NIS2UmsuCG).
>
> Art. 21 (2) der Richtlinie nennt **10 Mindestmaßnahmen** für „wesentliche" und „wichtige" Einrichtungen.

Stand: 2026-05-15 · Status-Legende: ✅ implementiert · 🚧 in Arbeit · 📋 geplant · ⛔ out of scope

---

## Art. 21 (2) — 10 Mindestmaßnahmen

### (a) Risikoanalyse und Konzepte für die Sicherheit von IT-Systemen
**Status:** 🚧 Phase 0+1
**Implementierung:**
- `docs/compliance/risk-register.md` — Risk Register mit Bewertung (Wahrscheinlichkeit × Auswirkung)
- `docs/compliance/statement-of-applicability.md` — SoA
- Threat-Model implizit über Defense-in-Depth-Architektur

### (b) Bewältigung von Sicherheitsvorfällen
**Status:** 🚧 Phase 2+5
**Implementierung:**
- AuditLog für alle sicherheitsrelevanten Events (`audit/AuditLog.java`)
- AnomalyDetector — Schwellenwerte für Failed Logins, Access Denied
- `docs/compliance/incident-response-playbook.md` — konkrete Eskalation
- Prometheus-Metriken für Incident-Indikatoren

### (c) Aufrechterhaltung des Betriebs (Backup-Management, Disaster Recovery, Krisenmanagement)
**Status:** ⛔ Out of Scope (Infrastruktur)
**Begründung:** Backups und DR sind Plattform-/Betreiber-Themen, nicht im Code demonstrierbar. Kunden-Hinweis im Playbook.

### (d) Sicherheit der Lieferkette (inkl. sicherheitsbezogene Aspekte der Beziehung zu Anbietern)
**Status:** 🚧 Phase 4
**Implementierung:**
- OWASP Dependency-Check in CI (`.github/workflows/security.yml`)
- CycloneDX SBOM bei jedem Build
- Dependabot wöchentlich (`.github/dependabot.yml`)
- Trivy-Scan auf Docker-Images
- Pinned Maven-Versionen, keine Snapshots in Releases
- `SECURITY.md` — Vulnerability Disclosure Policy

### (e) Sicherheitsmaßnahmen bei Erwerb, Entwicklung und Wartung von IT-Systemen
**Status:** 🚧 Phase 4
**Implementierung:**
- SpotBugs + FindSecBugs als statische Analyse
- Semgrep-Regeln in CI
- PR-Review-Workflow (code-reviewer + security-reviewer Agents)
- ADRs für jede Security-Entscheidung
- Konventionelle Commits + signed commits empfohlen

### (f) Konzepte und Verfahren zur Bewertung der Wirksamkeit von Risikomanagementmaßnahmen
**Status:** 🚧 Phase 2+5
**Implementierung:**
- Coverage-Reports (Tests ≥ 80 %)
- Security-Metriken via Micrometer/Prometheus
- AuditLog ermöglicht retrospektive Analyse
- KPIs im Playbook dokumentiert (MTTD, MTTR)

### (g) Grundlegende Verfahren im Bereich der Cyberhygiene und Schulungen
**Status:** ⛔ Out of Scope (organisatorisch)
**Hinweis:** Repository enthält Coding-Guidelines (`CLAUDE.md`) als Onboarding-Material für Entwickler.

### (h) Konzepte und Verfahren für den Einsatz von Kryptographie und ggf. Verschlüsselung
**Status:** 🚧 Phase 1+3
**Implementierung:**
- **In Transit:** TLS 1.3 enforced (HSTS-Header, HTTP→HTTPS-Redirect)
- **At Rest:** AES-256-GCM für PII (`crypto/AesGcmAttributeConverter.java`)
- **Auth:** JWT RS256 (asymmetric), Refresh-Token in HttpOnly-Cookie
- **Passwörter:** BCrypt cost ≥ 12 oder Argon2id
- **Schlüsselverwaltung:** Env-Vars (Demo) / Vault-Integration (dokumentiert)
- ADR: `docs/adr/0003-aes-gcm-for-pii.md`

### (i) Personalsicherheit, Zugriffskontrollen und Anlagenmanagement
**Status:** 🚧 Phase 1 (technisch) / ⛔ Personalbereich
**Implementierung (technisch):**
- RBAC mit Rollen USER, ADMIN, AUDITOR (`model/Role.java`)
- `@PreAuthorize` auf Service-Methoden
- Ownership-Checks (User darf nur eigene Tasks lesen/ändern)
- Least-Privilege via Spring Method Security
- Account-Lockout nach 5 Failed Logins

### (j) Verwendung von Multi-Faktor-Authentifizierung oder kontinuierlicher Authentifizierung
**Status:** 📋 Phase 1 (Stub)
**Implementierung:**
- TOTP-Endpoint-Skelett vorgesehen: `controller/MfaController.java`
- Empfehlung: WebAuthn/FIDO2 für Produktion (im README als Erweiterung dokumentiert)
- JWT Token kurzlebig (15 min) → de facto Re-Authentifizierung

---

## NIS2-Meldepflichten (Art. 23)

| Frist | Bezeichnung | Inhalt | Im Playbook |
|-------|-------------|--------|-------------|
| **24 h** | Frühwarnung (Early Warning) | Ob Vorfall vermutet böswillig ist, ob grenzüberschreitend | ✅ Schritt 3 |
| **72 h** | Vorfallsmeldung | Erstbewertung inkl. Schweregrad + IoCs | ✅ Schritt 4 |
| **1 Monat** | Abschlussbericht | Detaillierte Beschreibung, Ursache, Maßnahmen | ✅ Schritt 6 |

Siehe [incident-response-playbook.md](./incident-response-playbook.md) für konkrete Abläufe.

---

## Governance-Anforderung (Art. 20)

> NIS2 verlangt von der **Leitungsebene**, dass sie Risikomanagement-Maßnahmen genehmigt, überwacht und für deren Wirksamkeit haftbar ist.

**Im Showcase:**
- Code-Repository ist transparent dokumentiert
- ADRs zeigen Entscheidungs-Rationale
- Risk Register ist Management-tauglich (siehe `risk-register.md`)
- Kunden-Hinweis: Diese Software ersetzt keine Governance — sie ermöglicht sie.

---

## Sanktionen (Art. 34) — zur Information

- **Wesentliche Einrichtungen:** bis zu **10 Mio. €** oder **2 %** des weltweiten Jahresumsatzes
- **Wichtige Einrichtungen:** bis zu **7 Mio. €** oder **1,4 %**
- Persönliche Haftung der Geschäftsleitung möglich

**→** Dieses Showcase soll Kunden zeigen, dass technische NIS2-Konformität **lieferbar** ist — die organisatorischen Teile (Schulungen, Policies, Governance) müssen sie selbst etablieren.
