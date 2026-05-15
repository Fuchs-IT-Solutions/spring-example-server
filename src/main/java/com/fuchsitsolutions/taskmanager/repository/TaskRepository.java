package com.fuchsitsolutions.taskmanager.repository;

import com.fuchsitsolutions.taskmanager.model.Task;
import com.fuchsitsolutions.taskmanager.model.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatus(TaskStatus status);

    List<Task> findByCategoryId(Long categoryId);

    List<Task> findByDueDateBefore(LocalDate date);

    @Query("SELECT t FROM Task t WHERE t.status = :status AND t.category.id = :categoryId")
    List<Task> findByStatusAndCategoryId(@Param("status") TaskStatus status, @Param("categoryId") Long categoryId);
}
