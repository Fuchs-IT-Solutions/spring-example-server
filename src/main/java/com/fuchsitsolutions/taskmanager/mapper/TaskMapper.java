package com.fuchsitsolutions.taskmanager.mapper;

import com.fuchsitsolutions.taskmanager.dto.request.CreateTaskRequest;
import com.fuchsitsolutions.taskmanager.dto.request.UpdateTaskRequest;
import com.fuchsitsolutions.taskmanager.dto.response.TaskResponse;
import com.fuchsitsolutions.taskmanager.model.Task;
import com.fuchsitsolutions.taskmanager.model.enums.TaskStatus;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskResponse toResponse(Task task) {
        return new TaskResponse(
            task.getId(),
            task.getTitle(),
            task.getDescription(),
            task.getStatus(),
            task.getDueDate(),
            task.getCreatedAt(),
            task.getUpdatedAt(),
            task.getCategory() != null ? task.getCategory().getId() : null,
            task.getCategory() != null ? task.getCategory().getName() : null,
            task.getOwner() != null ? task.getOwner().getUsername() : null
        );
    }

    public Task toEntity(CreateTaskRequest request) {
        return Task.builder()
            .title(request.title())
            .description(request.description())
            .status(request.status() != null ? request.status() : TaskStatus.TODO)
            .dueDate(request.dueDate())
            .build();
    }

    public void updateEntity(UpdateTaskRequest request, Task task) {
        if (request.title() != null) {
            task.setTitle(request.title());
        }
        if (request.description() != null) {
            task.setDescription(request.description());
        }
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        if (request.dueDate() != null) {
            task.setDueDate(request.dueDate());
        }
    }
}
