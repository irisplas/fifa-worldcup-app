package com.example.ewdj_project.dto;

public record SpelerRankingDTO(
        Long userId,
        String gebruikersnaam,
        int score,
        int rang
) {
}