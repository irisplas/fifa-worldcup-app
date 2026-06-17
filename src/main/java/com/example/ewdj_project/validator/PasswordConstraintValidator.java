package com.example.ewdj_project.validator;

import com.example.ewdj_project.dto.RegistratieDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordConstraintValidator
        implements ConstraintValidator<ValidPasswords, RegistratieDTO> {

    @Override
    public void initialize(ValidPasswords constraintAnnotation) {
    }

    @Override
    public boolean isValid(
            RegistratieDTO dto,
            ConstraintValidatorContext context) {

        if (dto.password() == null ||
                dto.confirmPassword() == null) {
            return true;
        }

        boolean isValid =
                dto.password().equals(dto.confirmPassword());

        if (!isValid) {

            context.disableDefaultConstraintViolation();

            context.buildConstraintViolationWithTemplate(
                            context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("confirmPassword")
                    .addConstraintViolation();
        }

        return isValid;
    }
}