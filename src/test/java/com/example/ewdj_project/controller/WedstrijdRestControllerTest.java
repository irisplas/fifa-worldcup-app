package com.example.ewdj_project.controller;

import com.example.ewdj_project.config.SecurityConfig;
import com.example.ewdj_project.domein.Wedstrijd;
import com.example.ewdj_project.exception.WedstrijdNotFoundException;
import com.example.ewdj_project.service.WedstrijdService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WedstrijdRestController.class)
@Import(SecurityConfig.class)
class WedstrijdRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WedstrijdService wedstrijdService;

    private Wedstrijd maakWedstrijd(String landA, String landB) {
        return new Wedstrijd(
                landA, landB,
                LocalDateTime.of(2026, 7, 12, 21, 0),
                "New York", "MetLife", "1234");
    }

    @Test
    @WithMockUser
    void testGetAllWedstrijden_leegeLijst() throws Exception {
        when(wedstrijdService.getAllWedstrijden()).thenReturn(List.of());

        mockMvc.perform(get("/api/wedstrijden"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(wedstrijdService).getAllWedstrijden();
    }

    @Test
    @WithMockUser
    void testGetAllWedstrijden_nietLeeg() throws Exception {
        when(wedstrijdService.getAllWedstrijden())
                .thenReturn(List.of(maakWedstrijd("België", "Brazilië")));

        mockMvc.perform(get("/api/wedstrijden"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isNotEmpty())
                .andExpect(jsonPath("$[0].landA").value("België"))
                .andExpect(jsonPath("$[0].landB").value("Brazilië"));

        verify(wedstrijdService).getAllWedstrijden();
    }

    @Test
    @WithMockUser
    void testGetWedstrijd_gevonden() throws Exception {
        when(wedstrijdService.getWedstrijdByIdOrThrow(1L))
                .thenReturn(maakWedstrijd("België", "Brazilië"));

        mockMvc.perform(get("/api/wedstrijden/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.landA").value("België"))
                .andExpect(jsonPath("$.landB").value("Brazilië"));

        verify(wedstrijdService).getWedstrijdByIdOrThrow(1L);
    }

    @Test
    @WithMockUser
    void testGetWedstrijd_nietGevonden() throws Exception {
        when(wedstrijdService.getWedstrijdByIdOrThrow(999L))
                .thenThrow(new WedstrijdNotFoundException(999L));

        mockMvc.perform(get("/api/wedstrijden/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());

        verify(wedstrijdService).getWedstrijdByIdOrThrow(999L);
    }

    private static Stream<Arguments> datumData() {
        return Stream.of(
                Arguments.of("2026-06-20", "België", "Nederland"),
                Arguments.of("2026-07-01", "Frankrijk", "Spanje")
        );
    }

    @ParameterizedTest
    @MethodSource("datumData")
    @WithMockUser
    void testGetWedstrijdenByDatum_gevonden(String datum, String landA, String landB)
            throws Exception {

        when(wedstrijdService.getWedstrijdenByDatum(LocalDate.parse(datum)))
                .thenReturn(List.of(maakWedstrijd(landA, landB)));

        mockMvc.perform(get("/api/wedstrijden/datum/" + datum))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].landA").value(landA))
                .andExpect(jsonPath("$[0].landB").value(landB));

        verify(wedstrijdService).getWedstrijdenByDatum(LocalDate.parse(datum));
    }

    @Test
    @WithMockUser
    void testGetWedstrijdenByDatum_leeg() throws Exception {
        when(wedstrijdService.getWedstrijdenByDatum(any(LocalDate.class)))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/wedstrijden/datum/2026-06-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @WithMockUser
    void testGetCapaciteit_gevonden() throws Exception {
        when(wedstrijdService.getWedstrijdByIdOrThrow(1L))
                .thenReturn(maakWedstrijd("België", "Brazilië"));

        mockMvc.perform(get("/api/wedstrijden/1/capaciteit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.landA").value("België"))
                .andExpect(jsonPath("$.stadion").value("MetLife"))
                .andExpect(jsonPath("$.capaciteit").value(1234000));

        verify(wedstrijdService).getWedstrijdByIdOrThrow(1L);
    }

    @Test
    @WithMockUser
    void testGetCapaciteit_nietGevonden() throws Exception {
        when(wedstrijdService.getWedstrijdByIdOrThrow(999L))
                .thenThrow(new WedstrijdNotFoundException(999L));

        mockMvc.perform(get("/api/wedstrijden/999/capaciteit"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());

        verify(wedstrijdService).getWedstrijdByIdOrThrow(999L);
    }

    @Test
    @WithMockUser
    void testOngeldigeId_typeMismatch() throws Exception {
        mockMvc.perform(get("/api/wedstrijden/abc/capaciteit"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
    }
}