package com.example.ewdj_project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PrognoseDTO(
        @NotNull
        Long wedstrijdId,

        @Min(0)
        int voorspeldA,

        @Min(0)
        int voorspeldB
) {
}