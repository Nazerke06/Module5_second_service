package org.qazcodenarxoz.module5_2_11.controller.dto;

import jakarta.validation.constraints.NotNull;
import org.qazcodenarxoz.module5_2_11.enums.Status;

public record StatusUpdateRequest(
        @NotNull Status status
) {
}

