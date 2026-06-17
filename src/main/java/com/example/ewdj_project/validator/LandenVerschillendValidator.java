package com.example.ewdj_project.validator;

import com.example.ewdj_project.dto.WedstrijdDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class LandenVerschillendValidator
        implements ConstraintValidator<ValidLandenVerschillend, WedstrijdDTO> {

    @Override
    public void initialize(ValidLandenVerschillend constraintAnnotation) {
    }

    @Override
    public boolean isValid(WedstrijdDTO dto, ConstraintValidatorContext context) {
        if (dto.landA() == null || dto.landB() == null) {
            return true;
        }

        boolean isValid = !dto.landA().trim().equalsIgnoreCase(dto.landB().trim());

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("landB")
                    .addConstraintViolation();
        }

        return isValid;
    }
}