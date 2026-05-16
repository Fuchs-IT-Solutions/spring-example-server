#!/usr/bin/env bash
# End-to-End Verification: build + tests + smoke gegen lokalen Server.
# Exit-Code 0 = Showcase reproduzierbar.
#
# Voraussetzungen:
# - JDK 21 als JAVA_HOME (sonst Mockito-inline-Bug unter JDK 25)
# - jq installiert
# - curl installiert
# - Port 8080 frei

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

# Farben fuer Output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

step() { echo -e "\n${YELLOW}==> $*${NC}"; }
ok()   { echo -e "${GREEN}✓ $*${NC}"; }
fail() { echo -e "${RED}✗ $*${NC}" >&2; exit 1; }

# ===== 1. Build + Tests =====
step "1/8 Build & Tests"
./mvnw -B -ntp clean verify > /tmp/verify-mvn.log 2>&1 || {
    cat /tmp/verify-mvn.log
    fail "mvn verify failed"
}
ok "mvn verify gruen"

# SBOM-Check
if [[ -f target/task-manager-1.0.0-cyclonedx.json ]]; then
    ok "SBOM erzeugt: target/task-manager-1.0.0-cyclonedx.json"
else
    fail "SBOM nicht gefunden"
fi

# ===== 2. Server starten =====
step "2/8 Spring Boot starten"
./mvnw -q spring-boot:run > /tmp/server.log 2>&1 &
SERVER_PID=$!
trap "kill $SERVER_PID 2>/dev/null || true" EXIT

# Auf Health warten
echo -n "  warte auf Server"
for i in $(seq 1 60); do
    if curl -sf -o /dev/null http://localhost:8080/actuator/health 2>/dev/null; then
        echo
        ok "Server up nach ${i}s"
        break
    fi
    echo -n "."
    sleep 1
    if [[ $i -eq 60 ]]; then
        cat /tmp/server.log
        fail "Server startete nicht in 60s"
    fi
done

# ===== 3. Anonyme Public-Endpoints =====
step "3/8 Public Endpoints"
HEALTH=$(curl -s http://localhost:8080/actuator/health)
echo "$HEALTH" | jq -e '.status == "UP"' > /dev/null || fail "Health nicht UP"
ok "/actuator/health = UP"

curl -sf http://localhost:8080/actuator/info > /dev/null
ok "/actuator/info = 200"

PROM_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/actuator/prometheus)
[[ "$PROM_CODE" == "401" ]] || fail "Prometheus war $PROM_CODE statt 401"
ok "/actuator/prometheus = 401 ohne Auth"

# ===== 4. Login als USER =====
step "4/8 Login als alice (USER)"
ALICE_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username":"alice","password":"Alice@2025!"}' | jq -r .accessToken)
[[ -n "$ALICE_TOKEN" && "$ALICE_TOKEN" != "null" ]] || fail "Kein Token fuer alice"
ok "Token erhalten: ${ALICE_TOKEN:0:30}..."

# ===== 5. Tasks fuer alice =====
step "5/8 Tasks fuer alice"
TASKS=$(curl -s -H "Authorization: Bearer $ALICE_TOKEN" http://localhost:8080/api/v1/tasks)
TASK_COUNT=$(echo "$TASKS" | jq 'length')
ok "alice sieht $TASK_COUNT Tasks"
echo "$TASKS" | jq -e 'all(.ownerUsername == "alice")' > /dev/null \
    || fail "Mindestens ein Task gehoert nicht alice"

# ===== 6. AuditLog Access-Control =====
step "6/8 Audit-Authorization"
AUDIT_ALICE=$(curl -s -o /dev/null -w "%{http_code}" \
    -H "Authorization: Bearer $ALICE_TOKEN" \
    http://localhost:8080/api/v1/audit/logs)
[[ "$AUDIT_ALICE" == "403" ]] || fail "alice bekam $AUDIT_ALICE statt 403 bei /audit/logs"
ok "alice → /audit/logs = 403"

AUDITOR_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username":"auditor","password":"Auditor@2025!"}' | jq -r .accessToken)
AUDIT_OK=$(curl -s -o /dev/null -w "%{http_code}" \
    -H "Authorization: Bearer $AUDITOR_TOKEN" \
    http://localhost:8080/api/v1/audit/logs)
[[ "$AUDIT_OK" == "200" ]] || fail "auditor bekam $AUDIT_OK statt 200"
ok "auditor → /audit/logs = 200"

# ===== 7. Prometheus mit ADMIN =====
step "7/8 Prometheus als ADMIN"
ADMIN_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"Admin@2025!"}' | jq -r .accessToken)
METRICS=$(curl -s -H "Authorization: Bearer $ADMIN_TOKEN" \
    http://localhost:8080/actuator/prometheus)
echo "$METRICS" | grep -q "security_login_total" || fail "security_login_total fehlt"
ok "Prometheus-Metriken enthalten Security-Counter"

# ===== 8. GDPR Export =====
step "8/8 GDPR Datenexport"
EXPORT=$(curl -s -H "Authorization: Bearer $ALICE_TOKEN" \
    http://localhost:8080/api/v1/gdpr/export)
echo "$EXPORT" | jq -e '.user.username == "alice"' > /dev/null \
    || fail "GDPR Export funktionierte nicht"
ok "GDPR Export liefert alice-Daten"

echo
echo -e "${GREEN}=================================================="
echo -e " ✓ Showcase verifiziert — bereit fuer Public-Release"
echo -e "==================================================${NC}"
