package com.fuchsitsolutions.taskmanager.exception;

import com.fuchsitsolutions.taskmanager.model.enums.TaskStatus;

public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(TaskStatus from, TaskStatus to) {
        super(String.format("Invalid status transition from %s to %s", from, to));
    }

}
