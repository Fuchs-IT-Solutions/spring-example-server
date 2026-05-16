package com.fuchsitsolutions.taskmanager.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByPrincipal(String principal, Pageable pageable);

    Page<AuditLog> findByCategory(AuditLog.AuditCategory category, Pageable pageable);

    Page<AuditLog> findByEventAtBetween(LocalDateTime from, LocalDateTime to, Pageable pageable);

    long countByOutcomeAndCategoryAndEventAtAfter(
            AuditLog.AuditOutcome outcome,
            AuditLog.AuditCategory category,
            LocalDateTime since);
}
