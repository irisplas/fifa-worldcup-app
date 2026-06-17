package com.example.ewdj_project.dto;

import com.example.ewdj_project.validator.ValidChecksum;
import com.example.ewdj_project.validator.ValidLandenVerschillend;
import com.example.ewdj_project.validator.ValidWorldCupDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@ValidLandenVerschillend
@ValidChecksum
public record WedstrijdDTO(

        @NotBlank(message = "{wedstrijd.landA.NotBlank}")
        String landA,

        @NotBlank(message = "{wedstrijd.landB.NotBlank}")
        String landB,

        @NotBlank(message = "{wedstrijd.datum.NotBlank}")
        @ValidWorldCupDate(message = "{wedstrijd.datum.WorldCupPeriod}")
        String datum,

        @NotBlank(message = "{wedstrijd.stad.NotBlank}")
        String stad,

        @NotBlank(message = "{wedstrijd.stadion.NotBlank}")
        String stadion,

        @NotBlank
        @Pattern(regexp = "\\d{4}", message = "{wedstrijd.stadiumCode.Pattern}")
        String stadiumCode,

        @NotBlank(message = "{wedstrijd.checksum.NotBlank}")
        @Pattern(regexp = "\\d{1,2}", message = "{wedstrijd.checksum.Pattern}")
        String checksum
) {
}