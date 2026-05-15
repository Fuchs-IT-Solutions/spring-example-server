package com.fuchsitsolutions.taskmanager.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record CategoryDetailResponse(
    Long id,
    String name,
    String description,
    LocalDateTime createdAt,
    List<TaskResponse> tasks
) {}
