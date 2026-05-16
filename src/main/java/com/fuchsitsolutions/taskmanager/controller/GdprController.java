package com.fuchsitsolutions.taskmanager.controller;

import com.fuchsitsolutions.taskmanager.audit.AuditLog;
import com.fuchsitsolutions.taskmanager.audit.AuditService;
import com.fuchsitsolutions.taskmanager.dto.response.TaskResponse;
import com.fuchsitsolutions.taskmanager.mapper.TaskMapper;
import com.fuchsitsolutions.taskmanager.model.User;
import com.fuchsitsolutions.taskmanager.repository.TaskRepository;
import com.fuchsitsolutions.taskmanager.repository.UserRepository;
import com.fuchsitsolutions.taskmanager.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * GDPR-Endpoints — Datenexport und Right-to-Erasure (Art. 15 / Art. 17).
 * <p>
 * Erase pseudonymisiert den User-Datensatz statt zu loeschen, damit die
 * Audit-History (Envers + AuditLog) intakt bleibt (rechtmaessige Aufbewahrung
 * gem. lokalem Recht). Tasks werden geloescht (eigene PII des Users).
 * <p>
 * ISO 27001 A.5.34, A.8.10 (Information deletion), A.5.28 (Evidence).
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/gdpr")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class GdprController {

    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final AuditService auditService;

    @GetMapping("/export")
    public ResponseEntity<Map<String, Object>> exportMyData() {
        User user = currentUserService.getCurrentUser();
        List<TaskResponse> tasks = taskRepository.findByOwnerId(user.getId()).stream()
                .map(taskMapper::toResponse)
                .toList();

        auditService.record(AuditLog.AuditCategory.RESOURCE_ACCESS,
                "GDPR_EXPORT", user.getUsername(),
                AuditLog.AuditOutcome.SUCCESS, "User", user.getId().toString(),
                "Data export requested by data subject");

        Map<String, Object> payload = Map.of(
                "exportedAt", LocalDateTime.now().toString(),
                "user", Map.of(
                        "id", user.getId(),
                        "username", user.getUsername(),
                        "email", user.getEmail(),
                        "roles", user.getRoles(),
                        "createdAt", user.getCreatedAt(),
                        "lastLoginAt", user.getLastLoginAt()
                ),
                "tasks", tasks
        );
        return ResponseEntity.ok(payload);
    }

    /**
     * Right-to-Erasure (Art. 17). Pseudonymisiert den User und loescht seine
     * Tasks. Account wird deaktiviert. Audit-Spuren bleiben erhalten — das ist
     * mit Art. 17 Abs. 3 (e) DSGVO kompatibel, wenn die Verarbeitung zur
     * Geltendmachung von Rechtsanspruechen erforderlich ist.
     */
    @DeleteMapping("/erase")
    @Transactional
    public ResponseEntity<Map<String, String>> eraseMyData() {
        User user = currentUserService.getCurrentUser();
        String originalUsername = user.getUsername();

        // Tasks loeschen
        taskRepository.deleteAll(taskRepository.findByOwnerId(user.getId()));

        // User pseudonymisieren statt loeschen (Audit-Konsistenz)
        String pseudonym = "erased-" + UUID.randomUUID();
        user.setUsername(pseudonym);
        user.setEmail(pseudonym + "@erased.local");
        user.setPasswordHash("$2a$12$" + "x".repeat(53)); // dummy hash
        user.setEnabled(false);
        user.setLocked(true);
        userRepository.save(user);

        auditService.record(AuditLog.AuditCategory.RESOURCE_ACCESS,
                "GDPR_ERASE", originalUsername,
                AuditLog.AuditOutcome.SUCCESS, "User", user.getId().toString(),
                "Right-to-erasure executed, pseudonym=" + pseudonym);

        log.info("GDPR erasure executed: {} -> {}", originalUsername, pseudonym);
        return ResponseEntity.ok(Map.of(
                "status", "erased",
                "message", "Your data has been pseudonymized. Audit history retained per Art. 17(3)(e)."));
    }
}
