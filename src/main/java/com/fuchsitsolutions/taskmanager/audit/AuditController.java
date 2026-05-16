package com.fuchsitsolutions.taskmanager.audit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-only Zugang zum AuditLog — exklusiv für die AUDITOR-Rolle.
 * ISO 27001 A.8.34 (Protection of information systems during audit testing).
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/audit")
@PreAuthorize("hasRole('AUDITOR') or hasRole('ADMIN')")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogRepository repository;

    @GetMapping("/logs")
    public ResponseEntity<Page<AuditLog>> listLogs(
            @RequestParam(required = false) String principal,
            @RequestParam(required = false) AuditLog.AuditCategory category,
            @PageableDefault(size = 50, sort = "eventAt") Pageable pageable) {
        log.info("GET /api/v1/audit/logs principal={} category={}", principal, category);
        Page<AuditLog> page;
        if (principal != null && !principal.isBlank()) {
            page = repository.findByPrincipal(principal, pageable);
        } else if (category != null) {
            page = repository.findByCategory(category, pageable);
        } else {
            page = repository.findAll(pageable);
        }
        return ResponseEntity.ok(page);
    }
}
