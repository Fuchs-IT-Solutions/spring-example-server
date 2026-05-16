package com.fuchsitsolutions.taskmanager.monitoring;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationFailureLockedEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityMetricsTest {

    private SimpleMeterRegistry registry;
    private SecurityMetrics metrics;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        metrics = new SecurityMetrics(registry);
    }

    @Test
    void countsLoginSuccess() {
        Authentication auth = new UsernamePasswordAuthenticationToken("alice", "n/a", List.of());
        metrics.onLoginSuccess(new AuthenticationSuccessEvent(auth));

        assertThat(registry.counter("security_login_total", "outcome", "success").count())
                .isEqualTo(1.0);
    }

    @Test
    void countsLoginFailureAndLockoutSeparately() {
        Authentication auth = new UsernamePasswordAuthenticationToken("bob", "wrong");

        metrics.onLoginFailure(new AuthenticationFailureBadCredentialsEvent(
                auth, new BadCredentialsException("bad")));
        metrics.onLoginFailure(new AuthenticationFailureLockedEvent(
                auth, new LockedException("locked")));

        assertThat(registry.counter("security_login_total", "outcome", "failure").count())
                .isEqualTo(2.0);
        assertThat(registry.counter("security_account_locked_total").count())
                .isEqualTo(1.0);
    }
}
