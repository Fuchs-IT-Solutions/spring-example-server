#!/usr/bin/env bash
# Erzeugt ein self-signed Demo-Zertifikat fuer TLS-Showcase.
# NICHT FUER PRODUKTION — fuer Produktion einen CA-signierten Cert nutzen
# (Let's Encrypt, internal CA, etc.).
#
# ISO 27001 A.8.24 (Cryptography).

set -euo pipefail

KEYSTORE=src/main/resources/keystore-demo.p12
PASSWORD="${SSL_KEYSTORE_PASSWORD:-demo-password}"
ALIAS=task-manager
DNAME="CN=task-manager-demo,OU=Showcase,O=fuchsitsolutions,L=DE,C=DE"
VALIDITY=365

if [[ -f "$KEYSTORE" ]]; then
    echo "Keystore already exists at $KEYSTORE — delete it first to regenerate."
    exit 0
fi

mkdir -p "$(dirname "$KEYSTORE")"

keytool -genkeypair \
    -alias "$ALIAS" \
    -keyalg RSA \
    -keysize 4096 \
    -validity "$VALIDITY" \
    -storetype PKCS12 \
    -keystore "$KEYSTORE" \
    -storepass "$PASSWORD" \
    -dname "$DNAME" \
    -ext "san=dns:localhost,ip:127.0.0.1"

echo "Generated keystore: $KEYSTORE"
echo "Activate TLS via: ./mvnw spring-boot:run -Dspring-boot.run.profiles=tls"
echo "Then: curl -k https://localhost:8443/actuator/health"
