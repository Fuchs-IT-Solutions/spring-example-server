# Curl Demo-Flow

End-to-End-Beispiele gegen die laufende Server-Instanz. Vorausgesetzt:
`./mvnw spring-boot:run` läuft auf `http://localhost:8080`.

## 1. Public Endpoints (ohne Auth)

```bash
# Health-Check ist anonym
curl -s http://localhost:8080/actuator/health | jq
# → {"status":"UP","groups":["liveness","readiness"]}

# Info-Endpoint
curl -s http://localhost:8080/actuator/info | jq
# → {"app":{"name":"task-manager","compliance":"NIS2 + ISO 27001:2022 (technical controls)"}}

# Prometheus ist NICHT anonym (ADMIN-only)
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8080/actuator/prometheus
# → 401
```

## 2. Login als USER

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"Alice@2025!"}' | jq -r .accessToken)

echo "Token: ${TOKEN:0:30}..."
```

## 3. Tasks (eigene)

```bash
# alice sieht nur ihre eigenen Tasks
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/tasks | jq

# Neue Task erstellen (owner=alice automatisch)
curl -s -X POST http://localhost:8080/api/v1/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"NIS2-Mapping fertigstellen","status":"TODO","dueDate":"2026-06-30"}' | jq
```

## 4. Authorization-Grenzen testen

```bash
# alice (USER) versucht AuditLog — 403
curl -s -o /dev/null -w "AuditLog als USER: %{http_code}\n" \
  -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/audit/logs
# → 403

# Login als AUDITOR
AUDITOR_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"auditor","password":"Auditor@2025!"}' | jq -r .accessToken)

# AUDITOR darf AuditLog lesen
curl -s -H "Authorization: Bearer $AUDITOR_TOKEN" \
  "http://localhost:8080/api/v1/audit/logs?size=5" | jq '.content[] | {action,principal,outcome,eventAt}'
# → Login-Events von alice und auditor

# AUDITOR versucht Task zu loeschen — 403 (delete nur USER+ADMIN)
curl -s -o /dev/null -w "DELETE als AUDITOR: %{http_code}\n" \
  -X DELETE -H "Authorization: Bearer $AUDITOR_TOKEN" \
  http://localhost:8080/api/v1/tasks/1
# → 403
```

## 5. Rate Limiting demonstrieren

```bash
# 5 Logins pro Minute ist das Limit fuer /auth — 6. Request bekommt 429
for i in $(seq 1 6); do
  curl -s -o /dev/null -w "Try $i: %{http_code}\n" \
    -X POST http://localhost:8080/api/v1/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username":"none","password":"bad"}'
done
# → 401 401 401 401 401 429
```

## 6. GDPR-Endpoints

```bash
# Datenexport (Art. 15)
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/gdpr/export | jq

# Right-to-Erasure (Art. 17)
# ACHTUNG: pseudonymisiert den User unwiderruflich
# curl -X DELETE -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/gdpr/erase
```

## 7. Correlation-ID-Tracing

```bash
# Eigene Correlation-ID setzen — taucht in Logs und in Response wieder auf
CID="demo-$(date +%s)"
curl -sI -H "Authorization: Bearer $TOKEN" \
  -H "X-Correlation-ID: $CID" \
  http://localhost:8080/api/v1/tasks | grep -i correlation
# → X-Correlation-ID: demo-XXXXXXXXXX
```

## 8. Prometheus-Metriken (als ADMIN)

```bash
ADMIN_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@2025!"}' | jq -r .accessToken)

# Security-Counter abrufen
curl -s -H "Authorization: Bearer $ADMIN_TOKEN" \
  http://localhost:8080/actuator/prometheus | grep -E "security_login|security_account_locked|security_access_denied"
```
