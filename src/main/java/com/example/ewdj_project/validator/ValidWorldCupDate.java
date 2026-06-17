package com.example.ewdj_project.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = com.example.ewdj_project.validator.WorldCupDateValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidWorldCupDate {

    String message() default "Datum moet binnen de WK-periode vallen.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}