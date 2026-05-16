package com.fuchsitsolutions.taskmanager.monitoring;

import com.fuchsitsolutions.taskmanager.audit.AuditLog;
import com.fuchsitsolutions.taskmanager.audit.AuditLogRepository;
import com.fuchsitsolutions.taskmanager.audit.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Schwellenwert-basierter AnomalyDetector — laeuft minuetlich, schreibt
 * bei Schwellwert-Ueberschreitungen WARN + AuditLog (Category ANOMALY).
 * <p>
 * Schwellwerte sind absichtlich konservativ fuer Showcase. In Produktion:
 * pro Mandant, sliding-window, Verhaltens-Baseline (z.B. via Micrometer-
 * Distribution-Summaries).
 * <p>
 * ISO 27001 A.5.25 (Event Assessment), A.8.16 (Monitoring).
 * NIS2 Art. 21(2)(b), (c).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AnomalyDetector {

    /** Failed Logins in 1 Minute fuer SEV-2 Alert. */
    public static final int FAILED_LOGIN_THRESHOLD = 10;
    /** Access-Denied in 1 Minute fuer Authorization-Probing-Verdacht. */
    public static final int ACCESS_DENIED_THRESHOLD = 50;

    private final AuditLogRepository auditLogRepository;
    private final AuditService auditService;

    @Scheduled(fixedRateString = "${app.security.anomaly.interval-ms:60000}",
               initialDelayString = "${app.security.anomaly.initial-delay-ms:60000}")
    public void scanLastMinute() {
        LocalDateTime since = LocalDateTime.now().minusMinutes(1);

        long failedLogins = auditLogRepository.countByOutcomeAndCategoryAndEventAtAfter(
                AuditLog.AuditOutcome.FAILURE,
                AuditLog.AuditCategory.AUTHENTICATION,
                since);

        if (failedLogins >= FAILED_LOGIN_THRESHOLD) {
            String msg = String.format(
                    "Brute-force suspicion: %d failed logins in last 60s (threshold %d)",
                    failedLogins, FAILED_LOGIN_THRESHOLD);
            log.warn("ANOMALY: {}", msg);
            auditService.record(AuditLog.AuditCategory.ANOMALY, "BRUTE_FORCE_SUSPECTED",
                    "system", AuditLog.AuditOutcome.FAILURE, "LoginAttempts", null, msg);
        }

        long accessDenied = auditLogRepository.countByOutcomeAndCategoryAndEventAtAfter(
                AuditLog.AuditOutcome.DENIED,
                AuditLog.AuditCategory.AUTHORIZATION,
                since);

        if (accessDenied >= ACCESS_DENIED_THRESHOLD) {
            String msg = String.format(
                    "Authorization probing suspicion: %d access-denied in last 60s (threshold %d)",
                    accessDenied, ACCESS_DENIED_THRESHOLD);
            log.warn("ANOMALY: {}", msg);
            auditService.record(AuditLog.AuditCategory.ANOMALY, "AUTHZ_PROBING_SUSPECTED",
                    "system", AuditLog.AuditOutcome.FAILURE, "AuthorizationChecks", null, msg);
        }
    }
}
