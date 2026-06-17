package com.example.ewdj_project.validator;

import com.example.ewdj_project.dto.WedstrijdDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;


class WorldCupDateValidatorTest {

    private WorldCupDateValidator worldCupDateValidator;
    private Validator validator;

    @BeforeEach
    void beforeEach() {
        worldCupDateValidator = new WorldCupDateValidator();

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }


    private static Stream<Arguments> geldigeDatumData() {
        return Stream.of(
                Arguments.of((String) null),
                Arguments.of(""),
                Arguments.of("   "),
                Arguments.of("2026-06-11"),
                Arguments.of("2026-07-19"),
                Arguments.of("2026-07-01")
        );
    }

    @ParameterizedTest
    @MethodSource("geldigeDatumData")
    void testGeldigeDatum(String datum) {
        assertThat(worldCupDateValidator.isValid(datum, null)).isTrue();
    }

    private static Stream<Arguments> ongeldigeDatumData() {
        return Stream.of(
                Arguments.of("2026-06-10"),   // dag voor start
                Arguments.of("2026-07-20"),   // dag na einde
                Arguments.of("2025-12-31"),   // jaar voor WK
                Arguments.of("2027-01-01"),   // jaar na WK
                Arguments.of("11-06-2026"),   // fout formaat dd-MM-yyyy
                Arguments.of("11/06/2026"),   // fout formaat dd/MM/yyyy
                Arguments.of("geendatum")     // tekst
        );
    }

    @ParameterizedTest
    @MethodSource("ongeldigeDatumData")
    void testOngeldigeDatum(String datum) {
        assertThat(worldCupDateValidator.isValid(datum, null)).isFalse();
    }


    private WedstrijdDTO geldigeWedstrijd(String datum) {
        return new WedstrijdDTO("België", "Nederland", datum,
                "Brussel", "Koning Boudewijn", "1234", "70");
    }

    @Test
    void testGeldigeDatumInDTO_geenViolation() {
        Set<ConstraintViolation<WedstrijdDTO>> violations =
                validator.validate(geldigeWedstrijd("2026-07-01"));

        assertThat(violations).isEmpty();
    }

    private static Stream<Arguments> ongeldigeDatumInDTOData() {
        return Stream.of(
                Arguments.of("2026-05-01", "datum"),   // voor WK
                Arguments.of("2026-08-01", "datum"),   // na WK
                Arguments.of("geen-datum", "datum")    // fout formaat
        );
    }

    @ParameterizedTest
    @MethodSource("ongeldigeDatumInDTOData")
    void testOngeldigeDatumInDTO_violationOpDatum(String datum, String verwachtVeld) {
        Set<ConstraintViolation<WedstrijdDTO>> violations =
                validator.validate(geldigeWedstrijd(datum));

        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(
                v -> v.getPropertyPath().toString().equals(verwachtVeld));
    }
}