package org.qazcodenarxoz.module5_2_11.controller.dto;

import org.qazcodenarxoz.module5_2_11.entity.Task;
import org.qazcodenarxoz.module5_2_11.enums.Status;

import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        Status status,
        String createdBy,
        String updatedBy,
        LocalDateTime updatedAt
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCreatedBy(),
                task.getUpdatedBy(),
                task.getUpdatedAt()
        );
    }
}

