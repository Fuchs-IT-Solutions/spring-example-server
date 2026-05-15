package com.fuchsitsolutions.taskmanager.dto.request;

import com.fuchsitsolutions.taskmanager.model.enums.TaskStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateTaskRequest(
    @NotBlank(message = "Task title is required")
    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    String title,

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    String description,

    @FutureOrPresent(message = "Due date must be in the future or today")
    LocalDate dueDate,

    Long categoryId,

    TaskStatus status
) {}
