package com.example.ewdj_project.dto;

import com.example.ewdj_project.init.BuilderRegistratieDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static com.example.ewdj_project.init.InitRegistratieDTO.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests voor @ValidPasswords (custom annotation) en PasswordConstraintValidator.
 * Stijl: Validator via buildDefaultValidatorFactory + AssertJ + @ParameterizedTest.
 */
class RegistratieDTOTest {

    private Validator validator;

    @BeforeEach
    void beforeEach() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // ─── Geldige registraties ────────────────────────────────────────────────

    private static Stream<Arguments> geldigeRegistratieData() {
        return Stream.of(
                Arguments.of(OK_USERNAME, OK_PASSWORD, OK_CONFIRM_PASSWORD, OK_EMAIL),
                Arguments.of("abcd",      OK_PASSWORD, OK_CONFIRM_PASSWORD, OK_EMAIL),
                Arguments.of("abcdeabcde", OK_PASSWORD, OK_CONFIRM_PASSWORD, OK_EMAIL),
                Arguments.of(OK_USERNAME, "1234",      "1234",               OK_EMAIL),
                Arguments.of(OK_USERNAME, OK_PASSWORD, OK_CONFIRM_PASSWORD, "a@b.com")
        );
    }

    @ParameterizedTest
    @MethodSource("geldigeRegistratieData")
    void testGeldigeRegistratie(String username, String password,
                                String confirmPassword, String email) {
        // Arrange
        RegistratieDTO dto = BuilderRegistratieDTO.builder()
                .username(username).email(email)
                .password(password).confirmPassword(confirmPassword)
                .build().toDTO();

        // Act
        Set<ConstraintViolation<RegistratieDTO>> violations = validator.validate(dto);

        // Assert
        assertThat(violations).isEmpty();
    }

    // ─── Ongeldige registraties ──────────────────────────────────────────────

    private static Stream<Arguments> ongeldigeRegistratieData() {
        return Stream.of(
                // username te kort (@Size min=4)
                Arguments.of("abc", OK_PASSWORD, OK_CONFIRM_PASSWORD, OK_EMAIL, "username"),
                // username te lang (@Size max=15)
                Arguments.of("abcdeabcdeabcdea", OK_PASSWORD, OK_CONFIRM_PASSWORD, OK_EMAIL, "username"),
                // ongeldig e-mail (@Email)
                Arguments.of(OK_USERNAME, OK_PASSWORD, OK_CONFIRM_PASSWORD, "geenEmail", "email"),
                // password te kort (@Size min=4)
                Arguments.of(OK_USERNAME, "123", "123", OK_EMAIL, "password"),
                // wachtwoorden komen niet overeen (@ValidPasswords)
                Arguments.of(OK_USERNAME, OK_PASSWORD, OK_PASSWORD + "1", OK_EMAIL, "confirmPassword"),
                // confirmPassword leeg (@NotBlank)
                Arguments.of(OK_USERNAME, "1234", "", OK_EMAIL, "confirmPassword"),
                // confirmPassword spatie (@NotBlank)
                Arguments.of(OK_USERNAME, "1234", " ", OK_EMAIL, "confirmPassword")
        );
    }

    @ParameterizedTest
    @MethodSource("ongeldigeRegistratieData")
    void testOngeldigeRegistratie(String username, String password,
                                  String confirmPassword, String email,
                                  String verwachtVeld) {
        // Arrange
        RegistratieDTO dto = BuilderRegistratieDTO.builder()
                .username(username).email(email)
                .password(password).confirmPassword(confirmPassword)
                .build().toDTO();

        // Act
        Set<ConstraintViolation<RegistratieDTO>> violations = validator.validate(dto);

        // Assert: minstens één violation
        assertThat(violations).isNotEmpty();

        // Assert: violation op het verwachte veld
        assertThat(violations).anyMatch(
                v -> v.getPropertyPath().toString().equals(verwachtVeld));
    }
}