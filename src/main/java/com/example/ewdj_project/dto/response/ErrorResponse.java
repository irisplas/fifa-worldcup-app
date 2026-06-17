package com.example.ewdj_project.dto.response;

public record ErrorResponse(
        int status,
        String message,
        String timestamp
) {}