package com.fuchsitsolutions.taskmanager.audit;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Schreibt {@link AuditLog}-Einträge — append-only, niemals Update/Delete.
 * ISO 27001 A.5.28, A.8.15. NIS2 Art. 21(2)(b), (f).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    public static final String MDC_CORRELATION_ID = "correlationId";

    private final AuditLogRepository repository;

    @Autowired(required = false)
    private HttpServletRequest currentRequest;

    @Transactional
    public AuditLog record(AuditLog.AuditCategory category,
                           String action,
                           String principal,
                           AuditLog.AuditOutcome outcome,
                           String resourceType,
                           String resourceId,
                           String details) {
        AuditLog entry = AuditLog.builder()
                .category(category)
                .action(action)
                .principal(principal)
                .outcome(outcome)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .details(details)
                .ipAddress(resolveIp())
                .userAgent(resolveUserAgent())
                .correlationId(MDC.get(MDC_CORRELATION_ID))
                .build();

        AuditLog saved = repository.save(entry);
        log.debug("AUDIT category={} action={} principal={} outcome={}",
                category, action, principal, outcome);
        return saved;
    }

    @Transactional
    public AuditLog recordAuthentication(String action, String principal,
                                         AuditLog.AuditOutcome outcome, String details) {
        return record(AuditLog.AuditCategory.AUTHENTICATION, action, principal,
                outcome, null, null, details);
    }

    @Transactional
    public AuditLog recordAuthorization(String action, String principal,
                                        String resourceType, String resourceId, String details) {
        return record(AuditLog.AuditCategory.AUTHORIZATION, action, principal,
                AuditLog.AuditOutcome.DENIED, resourceType, resourceId, details);
    }

    private String resolveIp() {
        if (currentRequest == null) {
            return null;
        }
        String forwarded = currentRequest.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return currentRequest.getRemoteAddr();
    }

    private String resolveUserAgent() {
        if (currentRequest == null) {
            return null;
        }
        String ua = currentRequest.getHeader("User-Agent");
        return ua != null && ua.length() > 500 ? ua.substring(0, 500) : ua;
    }
}
