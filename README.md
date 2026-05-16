# Spring Boot · NIS2 + ISO 27001 Showcase

> Eine produktionsnahe Spring-Boot-3.4-Anwendung, die zeigt, wie die **technischen**
> Anforderungen aus **NIS2 (EU 2022/2555)** und **ISO/IEC 27001:2022 Annex A**
> in Code umsetzbar sind — mit ehrlich dokumentierten Grenzen.

[![CI](https://img.shields.io/badge/CI-GitHub_Actions-blue)](.github/workflows/ci.yml)
[![Security](https://img.shields.io/badge/Security-OWASP_DC_%2B_Trivy-green)](.github/workflows/security.yml)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-21_LTS-orange)](pom.xml)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.5-brightgreen)](pom.xml)

---

## Was dieses Repo zeigt

| Compliance-Block | Implementiert | Datei |
|------------------|--------------|-------|
| **Authentifizierung** — JWT RS256, BCrypt cost=12, Brute-Force-Lockout | ✅ | [`security/SecurityConfig.java`](src/main/java/com/fuchsitsolutions/taskmanager/security/SecurityConfig.java) |
| **RBAC + Method-Security** — USER / ADMIN / AUDITOR, Ownership-Filter | ✅ | [`service/TaskService.java`](src/main/java/com/fuchsitsolutions/taskmanager/service/TaskService.java) |
| **Rate Limiting** — Bucket4j (5/min auf /auth, 100/min sonst) | ✅ | [`security/RateLimitFilter.java`](src/main/java/com/fuchsitsolutions/taskmanager/security/RateLimitFilter.java) |
| **Audit Logging** — Envers History + AuditLog + Spring Security Events | ✅ | [`audit/`](src/main/java/com/fuchsitsolutions/taskmanager/audit/) |
| **Correlation-ID-Tracing** — `X-Correlation-ID` + MDC | ✅ | [`audit/CorrelationIdFilter.java`](src/main/java/com/fuchsitsolutions/taskmanager/audit/CorrelationIdFilter.java) |
| **Structured JSON Logs** — Logback + LogstashEncoder | ✅ | [`logback-spring.xml`](src/main/resources/logback-spring.xml) |
| **PII Encryption at Rest** — AES-256-GCM Attribute Converter | ✅ | [`crypto/EncryptedStringConverter.java`](src/main/java/com/fuchsitsolutions/taskmanager/crypto/EncryptedStringConverter.java) |
| **TLS 1.3** — Opt-In Profil mit Demo-Cert | ✅ | [`application-tls.properties`](src/main/resources/application-tls.properties) |
| **GDPR-Endpoints** — Export (Art. 15) + Erase mit Pseudonymisierung (Art. 17) | ✅ | [`controller/GdprController.java`](src/main/java/com/fuchsitsolutions/taskmanager/controller/GdprController.java) |
| **CI/CD Supply-Chain** — OWASP DC, CycloneDX SBOM, SpotBugs+FindSecBugs, Trivy | ✅ | [`.github/workflows/security.yml`](.github/workflows/security.yml) |
| **Container** — Distroless, non-root, HEALTHCHECK | ✅ | [`Dockerfile`](Dockerfile) |
| **Monitoring** — Actuator, Prometheus, SecurityMetrics, AnomalyDetector | ✅ | [`monitoring/`](src/main/java/com/fuchsitsolutions/taskmanager/monitoring/) |
| **Incident Response** — 24h/72h/1m NIS2-Meldepflicht-Playbook | ✅ Doku | [`docs/compliance/incident-response-playbook.md`](docs/compliance/incident-response-playbook.md) |

**Nicht enthalten (out of scope, ehrlich):** Organisatorische Controls (HR-Screening,
Awareness-Training), physische Sicherheit, Lieferantenverträge, ISMS-Governance.
Diese gehören in ein Unternehmens-ISMS, nicht in den Code. Siehe
[Statement of Applicability](docs/compliance/statement-of-applicability.md).

---

## Compliance-Mapping

- [ISO 27001:2022 Annex A Mapping](docs/compliance/iso27001-mapping.md) (alle 93 Controls mit Status)
- [NIS2 Art. 21 Mapping](docs/compliance/nis2-mapping.md) (alle 10 Mindestmaßnahmen)
- [Statement of Applicability (SoA)](docs/compliance/statement-of-applicability.md)
- [Risk Register](docs/compliance/risk-register.md)
- [Incident Response Playbook (24h/72h/1m)](docs/compliance/incident-response-playbook.md)
- [SBOM Policy](docs/compliance/sbom-policy.md)
- [Architecture Decision Records](docs/adr/)

---

## Quickstart

```bash
# 1. Build + Test
./mvnw -B verify

# 2. Server starten (H2 in-memory, HTTP/8080)
./mvnw spring-boot:run

# 3. Smoke-Test
bash scripts/verify-all.sh   # End-to-End: register → login → tasks → audit
```

### Mit TLS

```bash
bash scripts/generate-demo-cert.sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=tls
curl -k https://localhost:8443/actuator/health
```

### Mit Docker

```bash
docker build -t task-manager:demo .
docker run -p 8080:8080 task-manager:demo
```

---

## Demo-Credentials

> ⚠️ Vorhersagbar, **nur für Demo**. Werden vom `DemoDataInitializer` beim Start angelegt.

| User | Passwort | Rolle | Zugriff |
|------|----------|-------|---------|
| `admin` | `Admin@2025!` | ADMIN | Vollzugriff, Actuator, Audit |
| `auditor` | `Auditor@2025!` | AUDITOR | Read-only AuditLog + alle Tasks |
| `alice` | `Alice@2025!` | USER | nur eigene Tasks |
| `bob` | `Bob@2025!` | USER | nur eigene Tasks |

---

## API-Demo (curl)

Vollständiges Beispiel siehe [docs/demo/curl-examples.md](docs/demo/curl-examples.md).

```bash
# Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"Alice@2025!"}' | jq -r .accessToken)

# Tasks (eigene)
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/tasks | jq

# AuditLog ist nur fuer AUDITOR — alice bekommt 403
curl -s -o /dev/null -w "%{http_code}\n" -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/audit/logs   # → 403

# GDPR-Export
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/gdpr/export | jq
```

---

## Architektur

```mermaid
flowchart LR
    Client[Client] -->|HTTPS| LB[Reverse Proxy / Load Balancer]
    LB -->|HTTP/2 + Bearer JWT| App[Spring Boot App]
    App -->|JPA| DB[(PostgreSQL / H2)]
    App -->|Metrics| Prom[Prometheus]
    App -->|JSON Logs| Log[Log Aggregator]

    subgraph Filter Chain
        CID[CorrelationIdFilter] --> RL[RateLimitFilter]
        RL --> Sec[SecurityFilterChain<br/>JWT validate]
    end
```

Filter-Chain-Reihenfolge im Detail siehe [docs/architecture.md](docs/architecture.md).

---

## Verification

```bash
bash scripts/verify-all.sh
```

Skript läuft:
1. `mvn -B clean verify` (Tests + SBOM)
2. Server lokal starten
3. Login als alice → JWT → /tasks
4. Login als auditor → /audit/logs
5. Anonymous /actuator/health → 200, /actuator/prometheus → 401
6. Cleanup

Exit-Code 0 = Showcase reproduzierbar.

---

## Tech-Stack

| Layer | Technology |
|-------|------------|
| Build | Maven 3.9 |
| Sprache | Java 21 LTS |
| Framework | Spring Boot 3.4.5 |
| Security | Spring Security 6 (OAuth2 Resource Server, JWT RS256) |
| Persistence | JPA + Hibernate 6 + Envers |
| DB | H2 (Demo) / PostgreSQL (Profil `postgres`) |
| Crypto | AES-256-GCM (JPA AttributeConverter), TLS 1.3 |
| Rate Limit | Bucket4j 8 |
| Logging | Logback + Logstash JSON Encoder |
| Monitoring | Actuator + Micrometer + Prometheus |
| Audit | Hibernate Envers + Application-Level AuditLog |
| Container | Distroless Java 21 (non-root) |

---

## Beiträge

Siehe [CONTRIBUTING.md](CONTRIBUTING.md) und [SECURITY.md](SECURITY.md).

Lizenz: [Apache 2.0](LICENSE).

---

## Disclaimer

Dieses Projekt ist ein **Showcase** und kein zertifiziertes System. Die enthaltenen
Controls demonstrieren technische Patterns für NIS2- und ISO27001-konforme
Spring-Boot-Anwendungen. Eine formelle Zertifizierung erfordert ein vollständiges
**ISMS**, externe Audits und organisatorische Maßnahmen, die außerhalb dieses
Repositories liegen. Siehe [SoA](docs/compliance/statement-of-applicability.md)
für die exakte Abgrenzung.

Demo-Passwörter sind absichtlich vorhersagbar — **vor produktivem Einsatz austauschen**.
