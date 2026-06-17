package com.example.ewdj_project.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class WorldCupDateValidator implements ConstraintValidator<ValidWorldCupDate, String> {

    private static final LocalDate START = LocalDate.of(2026, 6, 11);
    private static final LocalDate END = LocalDate.of(2026, 7, 19);

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }

        try {
            // datetime-local stuurt "2026-06-26T12:44" door
            LocalDate date = value.contains("T")
                    ? LocalDate.parse(value.split("T")[0])
                    : LocalDate.parse(value);
            return !date.isBefore(START) && !date.isAfter(END);
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}