package com.example.ewdj_project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TeamRankingDTO(

        @NotNull
        Long id,

        @NotBlank
        @Size(min = 2, max = 50)
        String teamNaam,

        @Min(0)
        long totaalScore,

        @Min(0)
        long aantalLeden
) {
}