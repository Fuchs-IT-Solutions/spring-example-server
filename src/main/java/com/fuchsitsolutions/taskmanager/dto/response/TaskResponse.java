package com.fuchsitsolutions.taskmanager.dto.response;

import com.fuchsitsolutions.taskmanager.model.enums.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
    Long id,
    String title,
    String description,
    TaskStatus status,
    LocalDate dueDate,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    Long categoryId,
    String categoryName,
    String ownerUsername
) {}
