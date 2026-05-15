# Incident Response Playbook (NIS2-konform)

> Stand: 2026-05-15
> NIS2 Art. 23 verlangt:
> - **24 h** Frühwarnung (Early Warning)
> - **72 h** Vorfallsmeldung (Incident Notification)
> - **1 Monat** Abschlussbericht (Final Report)

---

## Schritt 0 — Vor dem Vorfall (Vorbereitung)

- [ ] Kontaktliste aktuell halten (CISO, Datenschutzbeauftragter, BSI-Meldestelle, Cyber-Versicherung)
- [ ] Templates für Meldungen vorbereitet (siehe `templates/`)
- [ ] AuditLog-Retention ≥ 1 Jahr konfiguriert
- [ ] Prometheus-Alerts aktiviert (Failed Logins, Access Denied, Anomalien)
- [ ] Tabletop-Exercise mind. 1x jährlich

---

## Schritt 1 — Detection (0–1 h)

**Quellen:**
- Prometheus-Alerts → PagerDuty/Opsgenie
- AuditLog (`/api/v1/audit/logs`) → AUDITOR-Rolle
- AnomalyDetector-Schwellenwerte:
  - > 10 Failed Logins/Minute/IP → Brute-Force-Verdacht
  - > 50 Access-Denied/Minute → Authorization-Probing
  - Plötzlicher Traffic-Spike >5x Baseline → DoS-Verdacht

**Sofortmaßnahmen:**
1. Vorfall-Ticket öffnen (Incident-ID)
2. Severity klassifizieren (siehe Matrix unten)
3. Incident Commander (IC) benennen
4. Kommunikations-Kanal eröffnen (dediziertes Slack/Teams-Channel)

### Severity-Matrix

| Level | Definition | Beispiel | NIS2-Meldung? |
|-------|-----------|----------|---------------|
| **SEV-1** | Aktiver Datenabfluss, Systemausfall | RCE in Produktion | Ja, 24h |
| **SEV-2** | Erhebliche Auswirkung, kein Datenabfluss | DoS, erfolgreicher Brute-Force | Wahrscheinlich, 24h prüfen |
| **SEV-3** | Begrenzte Auswirkung | Verdächtige Login-Versuche, behoben | Nein |
| **SEV-4** | Kein direkter Schaden | Bekannte CVE in Dependency | Nein |

---

## Schritt 2 — Containment (1–6 h)

**Technische Maßnahmen:**
- [ ] Betroffene Accounts deaktivieren (`UPDATE users SET enabled=false`)
- [ ] JWT-Token-Revocation Liste aktualisieren
- [ ] IP-Block per Reverse-Proxy/WAF
- [ ] Rate-Limits temporär verschärfen
- [ ] Bei Datenabfluss: Datenbank-Snapshot zur Forensik
- [ ] Logs/AuditLog exportieren und sichern (separates Storage)

**Dokumentation:**
- Jede Aktion mit Zeitstempel + Verantwortlichem in Incident-Ticket
- Screenshots, Log-Auszüge in `/incidents/INC-YYYYMMDD-NNN/evidence/`

---

## Schritt 3 — 24h Early Warning (NIS2 Art. 23 Abs. 4 a)

**Empfänger:** Zuständiges CSIRT (in DE: BSI) — `meldungen@bsi.bund.de`

**Inhalt (gem. § BSIG-E):**
- Verdacht auf böswillige Ursache (Ja/Nein/Unklar)
- Möglicher grenzüberschreitender Einfluss (Ja/Nein)
- Geschätzte betroffene Nutzerzahl
- Initial-Bewertung in 3–5 Sätzen

**Template:** [templates/24h-early-warning.md](./templates/24h-early-warning.md)

---

## Schritt 4 — 72h Incident Notification (Art. 23 Abs. 4 b)

**Inhalt:**
- Konkrete Beschreibung des Vorfalls
- Schweregrad und Auswirkung
- Indicators of Compromise (IoCs)
- Bisherige Maßnahmen
- Erste Ursachenhypothese
- Kontaktperson für CSIRT

**Template:** [templates/72h-notification.md](./templates/72h-notification.md)

---

## Schritt 5 — Eradication & Recovery (Tage 3–14)

**Eradication:**
- [ ] Root Cause identifiziert
- [ ] Patch/Fix entwickelt + getestet
- [ ] Security-Review des Patches (security-reviewer Agent)
- [ ] Deployment in Stages (Staging → Prod)

**Recovery:**
- [ ] Monitoring verschärft (1 Woche Beobachtung)
- [ ] Betroffene Nutzer informiert (DSGVO Art. 34, falls PII betroffen!)
- [ ] Reset gestohlener Credentials erzwingen
- [ ] AuditLog-Anomalien re-validiert

---

## Schritt 6 — 1-Monat Final Report (Art. 23 Abs. 4 c)

**Inhalt:**
- Detaillierte Beschreibung des Vorfalls + Zeitlinie
- Ursache + Indicators
- Auswirkung + ergriffene Maßnahmen
- Grenzüberschreitende Aspekte
- Lessons Learned
- Maßnahmen zur Vermeidung von Wiederholungen

**Template:** [templates/final-report.md](./templates/final-report.md)

---

## Schritt 7 — Post-Incident-Review (Lessons Learned)

**Innerhalb 14 Tage nach Abschluss:**
- Blameless Post-Mortem-Meeting
- Was lief gut? Was lief schlecht?
- Wurden alle Detection-Quellen genutzt?
- War MTTD/MTTR akzeptabel?
- Welche Schwachstelle-Klasse → Pattern für Future-Prevention?
- Update von Risk Register + ggf. neuen ADR
- Update Tabletop-Exercise mit diesem Szenario

---

## Kontakte (Template — vom Kunden zu befüllen)

| Rolle | Person | Telefon | Email |
|-------|--------|---------|-------|
| Incident Commander | [Name] | [+49…] | … |
| CISO | [Name] | … | … |
| Datenschutzbeauftragter (DSB) | [Name] | … | … |
| Legal | [Name] | … | … |
| Kommunikation/PR | [Name] | … | … |
| Cyber-Versicherung | [Anbieter] | … | … |
| **BSI CSIRT** | – | +49-228-99-9582-222 | csirt@bsi.bund.de |
| **BfDI (DSGVO-Meldung)** | – | – | meldungen@bfdi.bund.de |

---

## Wichtige KPIs

| KPI | Ziel | Messung |
|-----|------|---------|
| MTTD (Mean Time To Detect) | < 15 min für SEV-1/2 | AuditLog-Diff zwischen Event und Alert |
| MTTR (Mean Time To Resolve) | < 4 h für SEV-1 | Ticket-Lifetime |
| Coverage AuditLog | 100% Auth-Events | Stichproben quartalsweise |
| Drill-Quote | ≥ 1 Tabletop / Jahr | Calendar |
| 24h-NIS2-Meldung | 100 % eingehalten | Compliance-Review |
