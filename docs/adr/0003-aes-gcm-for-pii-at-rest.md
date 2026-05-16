# ADR-0003: AES-256-GCM Attribute-Converter für PII at Rest

**Status:** Accepted · **Datum:** 2026-05-16 · **Phase:** 3

## Kontext

ISO 27001 A.5.34 (Privacy & PII), A.8.24 (Cryptography) und NIS2 Art. 21(2)(h)
verlangen geeigneten Schutz personenbezogener Daten in Ruhe. Optionen:

- **DB-Native Encryption** (TDE in PostgreSQL/SQL Server) — Schutz vor Disk-Theft,
  aber kein Schutz vor SQL-Injection oder kompromittierten DB-Credentials
- **Anwendungs-seitige Verschlüsselung** — Schutz auch bei DB-Compromise, aber
  Lookups erschwert
- **HSM/Vault** — Operativer Aufwand, perfekt für Produktion, overkill für Showcase

## Entscheidung

**Anwendungs-seitige Verschlüsselung via JPA `@Converter`** mit AES-256-GCM,
zufälligem 12-Byte-IV pro Wert, 128-Bit Auth-Tag.

- `EncryptedStringConverter` als `@Converter`
- `User.email` mit `@Convert(converter = EncryptedStringConverter.class)`
- Key kommt aus `app.security.encryption.key-base64` (Env-Var-Override)
- Format in DB: `Base64(IV || ciphertext+tag)`

## Konsequenzen

**Vorteile:**
- PII bleibt verschlüsselt auch in DB-Dumps und auf Backup-Storage
- IV pro Wert verhindert "deterministic encryption leak" (gleicher Plaintext → gleicher Ciphertext)
- Compliance-Reviewer sehen sofort: NIST-zugelassener Algorithmus, AEAD-Modus

**Nachteile / Bekannte Einschränkung:**
- **`existsByEmail` funktioniert nicht mehr** über die verschlüsselte Spalte
  (zufälliges IV → unterschiedliche Ciphers pro Encrypt)
  → Workaround in Produktion: zusätzlicher Blind-Index als HMAC(SHA-256, key, lowercased(email))
  in separater Spalte. **Für Showcase nicht implementiert**, weil es vom Compliance-Pattern
  ablenkt
- Key-Rotation erfordert Re-Encryption aller Werte
  → in Produktion via Multi-Key-Versionierung (key-id im Ciphertext)

## Alternativen erwogen

- **HMAC statt Encryption für lookup-fähige Felder:** wäre für Email-Lookup besser,
  aber HMAC ist nicht reversibel — User könnten ihre eigene Email nicht mehr sehen
- **Deterministische Encryption (AES-SIV):** macht Lookups möglich, aber leakt Equality
  → für Email-Felder, die selten dupliziert werden, akzeptabel.
  Für Showcase haben wir uns gegen SIV entschieden, weil GCM "bekannter" ist

## Schlüsselmanagement in Produktion

Im Showcase: Env-Var mit Default-Key in `application.properties` (klar als DEMO markiert).

Produktions-Empfehlung:
- HashiCorp Vault Transit Engine oder AWS KMS
- Spring Cloud Vault Starter zum Auto-Reload
- 90-Tage-Rotation, geviewt durch ISO 27001 A.5.17

## Referenzen

- [NIST SP 800-38D: GCM mode](https://csrc.nist.gov/publications/detail/sp/800-38d/final)
- ISO 27001:2022 A.5.34, A.8.24, A.5.17
- NIS2 Art. 21(2)(h)
- DSGVO Art. 32(1)(a)
