package com.fuchsitsolutions.taskmanager.model.enums;

/**
 * RBAC-Rollen — siehe docs/compliance/iso27001-mapping.md (A.5.15, A.8.2).
 * USER:    Eigentümer von Tasks/Categories, Zugriff nur auf eigene Daten.
 * ADMIN:   Vollzugriff inkl. User-Management.
 * AUDITOR: Read-only-Zugriff auf AuditLog + Envers-History (Phase 2).
 */
public enum RoleName {
    USER,
    ADMIN,
    AUDITOR
}
