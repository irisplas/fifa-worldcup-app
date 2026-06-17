package com.example.ewdj_project.controller;

import com.example.ewdj_project.config.SecurityConfig;
import com.example.ewdj_project.domein.Wedstrijd;
import com.example.ewdj_project.dto.response.WedstrijdRestDTO;
import com.example.ewdj_project.service.ApiClient;
import com.example.ewdj_project.service.PrognoseService;
import com.example.ewdj_project.service.UserService;
import com.example.ewdj_project.service.WedstrijdService;
import reactor.core.publisher.Mono;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = WedstrijdController.class,
        excludeAutoConfiguration = UserDetailsServiceAutoConfiguration.class
)
@Import(SecurityConfig.class)
class WedstrijdControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WedstrijdService wedstrijdService;

    @MockitoBean
    private PrognoseService prognoseService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private ApiClient apiClient;

    private Wedstrijd maakWedstrijd() {
        return new Wedstrijd(
                "België", "Nederland",
                LocalDateTime.of(2026, 7, 1, 21, 0),
                "Brussel", "Koning Boudewijn", "1234"
        );
    }

    // GET /wedstrijden — overzicht publiek toegankelijk
    @Test
    void testOverzichtZonderLogin() throws Exception {
        when(wedstrijdService.getAlleWedstrijden()).thenReturn(List.of());

        mockMvc.perform(get("/wedstrijden"))
                .andExpect(status().isOk())
                .andExpect(view().name("wedstrijden/overzicht"))
                .andExpect(model().attributeExists("wedstrijden"));

        verify(wedstrijdService).getAlleWedstrijden();
    }

    @Test
    void testOverzichtMetWedstrijden() throws Exception {
        when(wedstrijdService.getAlleWedstrijden()).thenReturn(List.of(maakWedstrijd()));

        mockMvc.perform(get("/wedstrijden"))
                .andExpect(status().isOk())
                .andExpect(view().name("wedstrijden/overzicht"))
                .andExpect(model().attributeExists("wedstrijden"));
    }

    // GET /wedstrijden/{id} — detail publiek toegankelijk
    @Test
    void testDetailGevonden() throws Exception {
        Wedstrijd wedstrijd = maakWedstrijd();
        when(wedstrijdService.getWedstrijdById(1L)).thenReturn(Optional.of(wedstrijd));
        when(apiClient.getStadionCapaciteit(wedstrijd.getId()))
                .thenReturn(Mono.just(new WedstrijdRestDTO(1L, "België", "Nederland",
                        wedstrijd.getDatum(), "Brussel", "Koning Boudewijn", 1234000)));

        mockMvc.perform(get("/wedstrijden/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("wedstrijden/detail"))
                .andExpect(model().attributeExists("wedstrijd"))
                .andExpect(model().attribute("stadionCapaciteit", 1234000));

        verify(wedstrijdService).getWedstrijdById(1L);
    }

    @Test
    void testDetailNietGevonden() throws Exception {
        when(wedstrijdService.getWedstrijdById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/wedstrijden/999"))
                .andExpect(status().isOk())
                .andExpect(view().name("wedstrijden/detail"))
                .andExpect(model().attributeExists("fout"));
    }

    // GET /wedstrijden/toevoegen — publiek toegankelijk (/wedstrijden/** is permitAll)
    @Test
    void testToevoegenFormulierPubliek() throws Exception {
        mockMvc.perform(get("/wedstrijden/toevoegen"))
                .andExpect(status().isOk())
                .andExpect(view().name("wedstrijden/toevoegen"));
    }

    // POST /wedstrijden/toevoegen — geldig
    @Test
    @WithMockUser(roles = "USER")
    void testToevoegenPostGeldig() throws Exception {
        mockMvc.perform(post("/wedstrijden/toevoegen")
                        .with(csrf())
                        .param("landA", "België")
                        .param("landB", "Nederland")
                        .param("datum", "2026-07-01T21:00")
                        .param("stad", "Brussel")
                        .param("stadion", "Koning Boudewijn")
                        .param("stadiumCode", "1234")
                        .param("checksum", "70"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wedstrijden"));
    }

    // POST /wedstrijden/toevoegen — validatiefouten (lege velden)
    @Test
    @WithMockUser(roles = "USER")
    void testToevoegenPostOngeldig() throws Exception {
        mockMvc.perform(post("/wedstrijden/toevoegen")
                        .with(csrf())
                        .param("landA", "")
                        .param("landB", "")
                        .param("datum", "")
                        .param("stad", "")
                        .param("stadion", "")
                        .param("stadiumCode", "")
                        .param("checksum", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("wedstrijden/toevoegen"))
                .andExpect(model().hasErrors());
    }
}