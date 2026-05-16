# Contributing

Danke für dein Interesse an diesem NIS2/ISO27001-Showcase. Beiträge sind willkommen.

## Vor dem ersten Beitrag

1. Issue öffnen und Vorhaben kurz beschreiben (verhindert verlorene Arbeit)
2. Fork erstellen, Feature-Branch von `main`
3. Sicherheitsrelevante Findings **nicht** als public Issue — siehe [SECURITY.md](SECURITY.md)

## Coding Standards

- Java 21 LTS, Spring Boot 3.4
- 80%+ Test-Coverage für neue Features
- Conventional Commits: `feat(scope):`, `fix(scope):`, `docs(scope):` etc.
- Methods < 50 Zeilen, Files < 800 Zeilen
- Compliance-relevante Stellen mit ISO-Annex-A oder NIS2-Artikel-Referenz kommentieren

## Test-Anforderungen

- Unit-Test pro neuem Service/Filter/Converter
- Integration-Test für Auth-/Authz-relevante Änderungen (`@SpringBootTest`)
- Kein `permitAll` in Tests — `@WithMockUser` ist Pflicht (Compliance-Reviewer wollen Rollen sehen)

## Vor dem Pull Request

```bash
./mvnw -B clean verify           # alle Tests grün
./mvnw -P security verify        # OWASP + SpotBugs (CI macht das auch)
```

- [ ] Tests grün
- [ ] Kein neues HIGH/CRITICAL OWASP-Finding
- [ ] Dokumentation in `docs/compliance/` aktualisiert, falls Mapping geändert
- [ ] ADR in `docs/adr/` für nicht-triviale Architektur-Entscheidung
- [ ] CHANGELOG-Eintrag

## Pull-Request-Format

- Titel: Conventional-Commit-Stil
- Beschreibung: was, warum, ggf. Risiken
- Verlinkung zum Issue
- Screenshots/curl-Output für UI/API-Änderungen

## Compliance-Beiträge

Diese sind besonders wertvoll:
- Neue Controls aus ISO 27001 / NIS2, die noch ⛔ sind, mit Code + Doku
- Verbesserungen am Risk Register, an ADRs, am Playbook
- Übersetzungen (insb. englische Version der Compliance-Doku)

## Code of Conduct

Respektvoll, sachlich, evidenzbasiert. Disagreements werden mit Code, Tests oder
Standards-Zitaten ausgetragen, nicht mit Lautstärke.
