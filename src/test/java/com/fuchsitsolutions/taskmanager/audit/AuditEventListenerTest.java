package com.fuchsitsolutions.taskmanager.audit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditEventListenerTest {

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AuditEventListener listener;

    @Test
    void recordsLoginSuccess() {
        Authentication auth = new UsernamePasswordAuthenticationToken("alice", "n/a", List.of());

        listener.onAuthenticationSuccess(new AuthenticationSuccessEvent(auth));

        ArgumentCaptor<String> details = ArgumentCaptor.forClass(String.class);
        verify(auditService).recordAuthentication(
                eq("LOGIN_SUCCESS"),
                eq("alice"),
                eq(AuditLog.AuditOutcome.SUCCESS),
                details.capture());
        assertThat(details.getValue()).contains("Authorities");
    }

    @Test
    void recordsLoginFailure() {
        Authentication auth = new UsernamePasswordAuthenticationToken("alice", "wrong");
        AuthenticationFailureBadCredentialsEvent event =
                new AuthenticationFailureBadCredentialsEvent(auth, new BadCredentialsException("bad"));

        listener.onAuthenticationFailure(event);

        verify(auditService).recordAuthentication(
                eq("LOGIN_FAILURE"),
                eq("alice"),
                eq(AuditLog.AuditOutcome.FAILURE),
                eq("BadCredentialsException"));
    }
}
