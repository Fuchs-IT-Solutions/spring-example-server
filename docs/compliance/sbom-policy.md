# SBOM-Policy (Software Bill of Materials)

> ISO 27001 A.5.19 (Supplier Security), A.8.30 (Outsourced Development),
> NIS2 Art. 21(2)(d) Lieferketten-Sicherheit.

## Was wir generieren

Jeder Maven-Build erzeugt eine **CycloneDX-JSON-SBOM** unter
`target/bom.json`. Sie listet alle direkten und transitiven Abhaengigkeiten
mit Version, Lizenz, Hash und Repository-Quelle.

Aktivierung im Default-Build: ja (Plugin `cyclonedx-maven-plugin`, Phase `package`).

## Wann wir scannen

| Trigger | Tool | Aktion |
|---------|------|--------|
| Jeder Push/PR | CycloneDX | SBOM-Generierung |
| Jeder Push/PR | OWASP Dependency-Check (CI `security`-Profil) | CVE-Scan, CVSS ≥ 7 → Build-Fail |
| Wöchentlich (Mo 04:00 UTC) | OWASP DC + Trivy | Geplanter Scan auch ohne Code-Push |
| Manueller Release | Trivy auf Docker-Image | Image-Schwachstellen |
| Wöchentlich | Dependabot | Update-PRs |

## Wo wir SBOMs speichern

- **CI-Artifact:** GitHub Actions Workflow `security.yml` haengt `bom.json` als Artifact (90 Tage Retention) an.
- **Release:** Jeder Tag `v*` wird mit angehaengter `bom.json` versioniert.
- **Audit-Anfragen:** SBOM eines spezifischen Builds kann ueber GitHub-Actions-API rekonstruiert werden (Workflow-Runs mit Commit-SHA).

## Wie wir auf Findings reagieren

| Severity | SLA fuer Fix |
|----------|--------------|
| Critical (CVSS 9.0-10.0) | < 7 Tage, Out-of-Band-Release falls erforderlich |
| High (7.0-8.9) | < 30 Tage |
| Medium (4.0-6.9) | < 90 Tage |
| Low (0.1-3.9) | Backlog, beim naechsten Release |

False-Positives werden in `dependency-check-suppressions.xml` mit
**Begruendung + Datum + Reviewer** dokumentiert (ISO 27001 A.8.8 verlangt
nachvollziehbare Risk-Acceptance).

## NVD API Key

Fuer rate-limit-freie Scans benoetigt OWASP DC einen NVD-API-Key
(https://nvd.nist.gov/developers/request-an-api-key). Wird als
GitHub-Secret `NVD_API_KEY` hinterlegt. Ohne Key arbeitet der Scanner
funktionsfaehig, aber langsamer (5 Requests / 30s).
