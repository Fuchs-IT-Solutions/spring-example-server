# Security Policy

> Dieses Projekt ist ein NIS2/ISO27001-Showcase. Beiträge zu Sicherheits-Standards
> sind ausdrücklich erwünscht.

## Supported Versions

| Version | Supported |
|---------|-----------|
| `main` | ✅ Aktive Entwicklung |
| Tags `0.x` | Showcase / pre-1.0 — kein Long-term Support |

Vor `1.0.0` gibt es keinen formellen Wartungszeitplan. Bitte gegen `main` entwickeln.

## Reporting a Vulnerability

**Bitte melde Sicherheitsprobleme NICHT als public GitHub Issue.**

Stattdessen:

1. **E-Mail:** `security@fuchsitsolutions.com` (PGP-Key auf Anfrage)
2. **Alternativ:** Private Vulnerability Reporting via GitHub
   (Repo-Tab „Security" → „Report a vulnerability")

Bitte enthalten:

- Betroffene Version / Commit-SHA
- Reproduktionsschritte (idealerweise als minimaler PoC)
- Vermutete Auswirkung (Confidentiality / Integrity / Availability)
- Vorschlag zur Behebung, falls möglich

## Coordinated Disclosure

Wir orientieren uns an einer **90-Tage-Disclosure-Frist** ab Erstmeldung:

| Tag | Aktion |
|-----|--------|
| 0   | Eingangsbestätigung innerhalb 72h |
| 1–7 | Trage des Issues, Severity-Einschätzung (CVSS v3.1) |
| 7–60 | Fix-Entwicklung + Review |
| 60–90 | Release + Public Advisory (CVE falls applicable) |
| 90+ | Disclosure auch ohne Fix, falls Hersteller-Reaktion fehlt |

Bei aktiver Ausnutzung in freier Wildbahn kann die Frist verkürzt werden.

## Severity-Klassifizierung

Wir verwenden CVSS v3.1:

- **Critical (9.0–10.0):** Fix priorisiert, Out-of-Band-Release möglich
- **High (7.0–8.9):** Fix im nächsten geplanten Release
- **Medium (4.0–6.9):** Fix im übernächsten Release oder geplant
- **Low (0.1–3.9):** Backlog, dokumentiert

## NIS2 / ISO 27001 Bezug

Diese Policy implementiert:

- ISO 27001 A.5.7 (Threat Intelligence)
- ISO 27001 A.5.24–A.5.27 (Incident Management)
- ISO 27001 A.8.8 (Vulnerability Management)
- NIS2 Art. 21(2)(b) Bewältigung von Sicherheitsvorfällen
- NIS2 Art. 21(2)(d) Sicherheit der Lieferkette

Siehe auch [`docs/compliance/incident-response-playbook.md`](docs/compliance/incident-response-playbook.md).

## Anerkannte Forscher

Wer eine Schwachstelle verantwortlich offenlegt, wird (auf Wunsch) in der
`CHANGELOG.md` und im Release Advisory genannt.

## Aus dem Scope

- Phishing / Social Engineering gegen Maintainer
- DoS gegen die Demo-Instanz (es gibt keine)
- Vulnerabilities in den **Demo-Credentials** (admin/Admin@2025! etc.) —
  diese sind absichtlich vorhersagbar und im README dokumentiert
- Probleme in nicht von uns gepflegten Dependencies, die nicht aktiv ausnutzbar sind
