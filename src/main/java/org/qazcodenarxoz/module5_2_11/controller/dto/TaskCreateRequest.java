package org.qazcodenarxoz.module5_2_11.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record TaskCreateRequest(
        @NotBlank String title,
        String description
) {
}

