package com.fuchsitsolutions.taskmanager.audit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.access.event.AbstractAuthorizationEvent;
import org.springframework.security.access.event.AuthorizationFailureEvent;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Hängt sich an Spring Security Application-Events und persistiert sie als
 * {@link AuditLog}-Einträge. ISO 27001 A.5.28, A.8.15, A.8.16.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditEventListener {

    private final AuditService auditService;

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        Authentication auth = event.getAuthentication();
        auditService.recordAuthentication(
                "LOGIN_SUCCESS",
                auth.getName(),
                AuditLog.AuditOutcome.SUCCESS,
                "Authorities: " + auth.getAuthorities());
    }

    @EventListener
    public void onAuthenticationFailure(AbstractAuthenticationFailureEvent event) {
        String principal = event.getAuthentication() != null ? event.getAuthentication().getName() : "unknown";
        auditService.recordAuthentication(
                "LOGIN_FAILURE",
                principal,
                AuditLog.AuditOutcome.FAILURE,
                event.getException().getClass().getSimpleName());
    }

    @EventListener
    public void onAuthorizationDenied(AuthorizationDeniedEvent<?> event) {
        Authentication auth = event.getAuthentication() != null ? event.getAuthentication().get() : null;
        String principal = auth != null ? auth.getName() : "anonymous";
        auditService.recordAuthorization(
                "ACCESS_DENIED",
                principal,
                event.getObject() != null ? event.getObject().getClass().getSimpleName() : null,
                null,
                "decision=" + event.getAuthorizationDecision());
    }

    @EventListener
    public void onLegacyAuthorizationFailure(AuthorizationFailureEvent event) {
        Authentication auth = event.getAuthentication();
        String principal = auth != null ? auth.getName() : "anonymous";
        auditService.recordAuthorization(
                "ACCESS_DENIED_LEGACY",
                principal,
                event.getSource() != null ? event.getSource().getClass().getSimpleName() : null,
                null,
                event.getAccessDeniedException().getMessage());
    }

    /** Fallback für andere Authorization-Events (z.B. PublicInvocationEvent). */
    @EventListener
    public void onAuthorization(AbstractAuthorizationEvent event) {
        log.trace("Authorization event: {}", event.getClass().getSimpleName());
    }
}
