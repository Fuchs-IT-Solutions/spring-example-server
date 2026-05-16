package com.fuchsitsolutions.taskmanager.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.stereotype.Component;

/**
 * Prometheus-Counter fuer sicherheitsrelevante Events.
 * Wird vom AnomalyDetector ausgewertet, fliesst in NIS2 Detection-Pflicht.
 * ISO 27001 A.8.16 (Monitoring). NIS2 Art. 21(2)(b), (f).
 */
@Component
public class SecurityMetrics {

    private final Counter loginSuccessCounter;
    private final Counter loginFailureCounter;
    private final Counter accountLockedCounter;
    private final Counter accessDeniedCounter;

    public SecurityMetrics(MeterRegistry registry) {
        this.loginSuccessCounter = Counter.builder("security_login_total")
                .tag("outcome", "success")
                .description("Anzahl erfolgreicher Logins")
                .register(registry);
        this.loginFailureCounter = Counter.builder("security_login_total")
                .tag("outcome", "failure")
                .description("Anzahl fehlgeschlagener Logins")
                .register(registry);
        this.accountLockedCounter = Counter.builder("security_account_locked_total")
                .description("Anzahl Account-Lockouts (Brute-Force-Schutz)")
                .register(registry);
        this.accessDeniedCounter = Counter.builder("security_access_denied_total")
                .description("Anzahl Authorization-Denied-Entscheidungen")
                .register(registry);
    }

    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        loginSuccessCounter.increment();
    }

    @EventListener
    public void onLoginFailure(AbstractAuthenticationFailureEvent event) {
        loginFailureCounter.increment();
        if (event.getException() instanceof LockedException) {
            accountLockedCounter.increment();
        }
    }

    @EventListener
    public void onAccessDenied(AuthorizationDeniedEvent<?> event) {
        accessDeniedCounter.increment();
    }

    public double currentFailedLogins() {
        return loginFailureCounter.count();
    }

    public double currentAccessDenied() {
        return accessDeniedCounter.count();
    }
}
