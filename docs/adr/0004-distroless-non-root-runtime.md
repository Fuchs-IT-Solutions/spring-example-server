# ADR-0004: Distroless + Non-Root Container-Runtime

**Status:** Accepted · **Datum:** 2026-05-16 · **Phase:** 4b

## Kontext

ISO 27001 A.8.7 (Container/Endpoint Protection) und NIS2 Art. 21(2)(d)
(Lieferketten-Sicherheit) verlangen minimale Angriffsoberflächen im
Runtime-Image.

## Entscheidung

Multi-Stage Build mit `gcr.io/distroless/java21-debian12:nonroot` als Runtime-Image.

- **Stage 1 (Builder):** `maven:3.9-eclipse-temurin-21` mit Layer-Cache für Deps
- **Stage 2 (Runtime):** Distroless Java 21
- `USER nonroot:nonroot` (UID 65532)
- `HEALTHCHECK` als Java-Aufruf (kein wget/curl im Image verfügbar)
- Nur das app.jar wird kopiert, keine Build-Tools im Runtime

## Konsequenzen

**Vorteile:**
- Image enthält **kein Shell, kein Paketmanager, keine GNU-Tools** → drastisch
  reduzierte Angriffsoberfläche
- `USER nonroot` verhindert Privilege-Escalation bei Container-Compromise
- Image-Größe ~250 MB (vs. ~500+ MB bei alpine/temurin)
- Trivy-Scans haben dadurch deutlich weniger Findings

**Nachteile:**
- Debugging im laufenden Container ist umständlicher (kein `docker exec sh`)
  → Workaround: `gcr.io/distroless/java21-debian12:debug-nonroot` für Dev,
  in CI auf normal switchen
- HEALTHCHECK kompliziert (kein wget) → vollständige Probes besser auf K8s
  liveness/readiness via Actuator-Endpoint

## Build-Größen-Vergleich

| Image | Größe | CVEs (Trivy CRITICAL+HIGH typisch) |
|-------|-------|------------------------------------|
| `eclipse-temurin:21-jre` | ~430 MB | 5-15 |
| `gcr.io/distroless/java21-debian12:nonroot` | ~250 MB | 0-2 |
| `eclipse-temurin:21-jre-alpine` | ~310 MB | 2-8 |

(Werte exemplarisch, ändern sich mit Updates.)

## Referenzen

- [Distroless Images on GitHub](https://github.com/GoogleContainerTools/distroless)
- ISO 27001:2022 A.8.7, A.8.28
- NIS2 Art. 21(2)(d)
- [NIST SP 800-190: Application Container Security Guide](https://nvlpubs.nist.gov/nistpubs/SpecialPublications/NIST.SP.800-190.pdf)
