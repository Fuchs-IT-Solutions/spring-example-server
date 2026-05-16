# ADR-0001: Spring Security mit JWT RS256 statt Session-Cookies

**Status:** Accepted · **Datum:** 2026-05-15 · **Phase:** 1

## Kontext

Der Showcase muss eine Authentifizierungs-Mechanik wählen, die:
- ISO 27001 A.5.17 (Authentication Information) und NIS2 Art. 21(2)(i) erfüllt
- statless skaliert (für Container-Orchestrierung)
- für Reviewer und Kunden gut verständlich ist
- mit Spring Security 6 idiomatisch ist

Optionen: Session-Cookies (Spring Security Default), JWT (HMAC), JWT (RS256),
OAuth2 mit externem IdP (Keycloak).

## Entscheidung

**JWT RS256 mit `spring-boot-starter-oauth2-resource-server`** als Authenticator
und einem internen Schlüsselpaar.

- Asymmetric (RS256) statt HMAC: erlaubt Verteilung von Public-Keys an andere Services
  ohne Geheimnis-Teilen
- Access-Token-TTL 15 Minuten, Refresh-Token 7 Tage
- Demo: RSA-Keys werden beim Startup im Memory generiert
- Produktion: Keystore/HSM-Integration vorgesehen (dokumentiert, nicht implementiert)

## Konsequenzen

**Vorteile:**
- Stateless API, horizontal skalierbar
- Compliance-Reviewer sehen ein gängiges Industry-Pattern (kein NIH)
- Spring Security 6 OAuth2 Resource Server ist idiomatisch und gut dokumentiert
- Public-Key-Verteilung erlaubt zukünftige Service-to-Service-Verifikation

**Nachteile:**
- JWT-Revocation erfordert zusätzliche Infrastruktur (Token-Blacklist oder kurze TTLs)
  → Lösung: 15-min-TTL + Refresh-Token-Pattern minimiert das Fenster
- Demo-Keys sind ephemeral → bei Restart sind alle bisherigen Tokens ungültig
  → Akzeptabel für Showcase, dokumentiert im README

## Alternativen erwogen

- **Session-Cookies:** zu stateful für Container-Demos, erforderliche Session-Store
  hätte Komplexität ohne Lernwert hinzugefügt
- **JWT HMAC:** geht für single-Service, aber wir wollen "verteilbares" Pattern zeigen
- **Keycloak:** zusätzlicher Stack erschwert "Quick Start in 3 Befehlen"
  → Alternative für Phase 7+, dokumentiert als Future Enhancement

## Referenzen

- [Spring Security OAuth2 Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
- ISO 27001:2022 A.5.17, A.8.5
- NIS2 Art. 21(2)(i), (j)
