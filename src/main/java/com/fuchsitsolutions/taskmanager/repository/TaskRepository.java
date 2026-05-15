package com.fuchsitsolutions.taskmanager.repository;

import com.fuchsitsolutions.taskmanager.model.Task;
import com.fuchsitsolutions.taskmanager.model.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByStatus(TaskStatus status);

    List<Task> findByCategoryId(Long categoryId);

    List<Task> findByDueDateBefore(LocalDate date);

    @Query("SELECT t FROM Task t WHERE t.status = :status AND t.category.id = :categoryId")
    List<Task> findByStatusAndCategoryId(@Param("status") TaskStatus status, @Param("categoryId") Long categoryId);

    // ===== Ownership-Filter (ISO 27001 A.5.18, A.8.3) =====

    List<Task> findByOwnerId(Long ownerId);

    List<Task> findByOwnerIdAndStatus(Long ownerId, TaskStatus status);

    List<Task> findByOwnerIdAndCategoryId(Long ownerId, Long categoryId);

    List<Task> findByOwnerIdAndDueDateBefore(Long ownerId, LocalDate date);

    Optional<Task> findByIdAndOwnerId(Long id, Long ownerId);
}
