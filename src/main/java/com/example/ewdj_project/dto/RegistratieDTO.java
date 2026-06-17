package com.example.ewdj_project.dto;

import com.example.ewdj_project.validator.ValidPasswords;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@ValidPasswords
public record RegistratieDTO(

        @NotBlank(message = "{registratie.username.NotBlank}")
        @Size(min = 4, max = 15, message = "{registratie.username.Size}")
        String username,

        @NotBlank(message = "{registratie.email.NotBlank}")
        @Email(message = "{registratie.email.Email}")
        String email,

        @NotBlank(message = "{registratie.password.NotBlank}")
        @Size(min = 4, max = 20, message = "{registratie.password.Size}")
        String password,

        @NotBlank(message = "{registratie.confirmPassword.NotBlank}")
        String confirmPassword
) {
}