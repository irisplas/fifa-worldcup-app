package com.example.ewdj_project.validator;

import com.example.ewdj_project.dto.WedstrijdDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ChecksumValidator
        implements ConstraintValidator<ValidChecksum, WedstrijdDTO> {

    @Override
    public void initialize(ValidChecksum constraintAnnotation) {
    }

    @Override
    public boolean isValid(WedstrijdDTO dto, ConstraintValidatorContext context) {
        if (dto.stadiumCode() == null || dto.checksum() == null) {
            return true;
        }

        // stadiumCode moet 4 cijfers zijn
        if (!dto.stadiumCode().matches("\\d{4}")) {
            return true;
        }

        int verwachteChecksum = Integer.parseInt(dto.stadiumCode()) % 97;
        boolean isValid;
        try {
            isValid = Integer.parseInt(dto.checksum()) == verwachteChecksum;
        } catch (NumberFormatException e) {
            isValid = false;
        }

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("checksum")
                    .addConstraintViolation();
        }

        return isValid;
    }
}