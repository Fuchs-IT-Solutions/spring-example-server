# ADR-0002: Hibernate Envers für Daten-History + Custom AuditLog für Security-Events

**Status:** Accepted · **Datum:** 2026-05-15 · **Phase:** 2

## Kontext

ISO 27001 A.5.28 (Evidence Collection) und A.8.15 (Logging) verlangen
nachvollziehbare Aufzeichnung von:
1. **Datenänderungen** — wer hat welches Feld wann von X auf Y geändert?
2. **Sicherheitsereignissen** — Logins, Failed-Logins, Access-Denied, GDPR-Aktionen

Beides in einer Tabelle abzubilden bringt Konflikte (Tooling, Retention, Indizierung).

## Entscheidung

**Zwei getrennte Mechanismen:**

1. **Hibernate Envers** für Daten-History pro Entity
   - `@Audited` auf Task, Category, User
   - Schema: `_AUD`-Tabellen + `REVINFO`
   - Generierte Tooling-Reviews (`AuditReader` im Envers-API)
   - User.passwordHash ist `@NotAudited` — kein Hash im History-Log

2. **Custom `AuditLog`-Entity** für Security/Application-Events
   - Append-only, nie UPDATE/DELETE
   - Felder: category, action, principal, outcome, ip, userAgent, correlationId, details
   - Spring Security Event Listener füllt es automatisch
   - REST-Endpoint `/api/v1/audit/logs` für AUDITOR

## Konsequenzen

**Vorteile:**
- Klare Trennung: Daten-Lineage (Envers) vs. Sicherheits-Trail (AuditLog)
- Envers ist battle-tested, keine eigene Implementierung
- AuditLog kann eigene Retention-Policy haben (z.B. WORM-Storage, 1 Jahr)
- Beide werden gemeinsam in DSGVO/NIS2-Audits als Evidence akzeptiert

**Nachteile:**
- Zwei Tabellen-Mechanismen zu erklären
- Etwas mehr Storage-Overhead durch _AUD-Tabellen
  → Akzeptabel; alternativ Envers-Audit-Strategien (validity-strategy) für Compaction

## Spring Data JPA Auditing — bewusst nicht aktiviert

`@EnableJpaAuditing` mit `@CreatedDate` / `@LastModifiedDate` wurde diskutiert,
aber **nicht eingeführt**:
- Wäre redundant zu existierenden Hibernate `@CreationTimestamp` / `@UpdateTimestamp`
- Hätte `AuditorAware<User>`-Implementation erfordert, die mit dem SecurityContext
  koppelt — nicht wertvoll für Showcase

## Referenzen

- [Hibernate Envers Documentation](https://docs.jboss.org/hibernate/orm/6.5/userguide/html_single/Hibernate_User_Guide.html#envers)
- ISO 27001:2022 A.5.28, A.8.15, A.8.16
- NIS2 Art. 21(2)(b), (f)
