package com.example.ewdj_project.security;

import com.example.ewdj_project.config.SecurityConfig;
import com.example.ewdj_project.controller.AdminWedstrijdController;
import com.example.ewdj_project.controller.IndexController;
import com.example.ewdj_project.controller.WedstrijdRestController;
import com.example.ewdj_project.service.TeamService;
import com.example.ewdj_project.service.UserService;
import com.example.ewdj_project.service.WedstrijdService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(
        controllers = {IndexController.class, AdminWedstrijdController.class, WedstrijdRestController.class},
        excludeAutoConfiguration = UserDetailsServiceAutoConfiguration.class
)
@Import(SecurityConfig.class)
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TeamService teamService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private WedstrijdService wedstrijdService;

    // login view
    @Test
    void loginGet() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    // USER rol → toegang tot publieke pagina
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void testAccessWithUserRole() throws Exception {
        when(teamService.getTop10Teams()).thenReturn(List.of());

        mockMvc.perform(get("/top10"))
                .andExpect(status().isOk())
                .andExpect(view().name("teams/top10"))
                .andExpect(model().attributeExists("teams"));
    }

    // verkeerde rol → 403 forbidden op beveiligde pagina (/admin/** vereist ADMIN)
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void testNoAccessWithWrongUserRole() throws Exception {
        mockMvc.perform(get("/admin/wedstrijden"))
                .andExpect(status().isForbidden());
    }

    // niet ingelogd → redirect naar /login op beveiligde pagina
    @Test
    void testNoAccessWithoutLogin() throws Exception {
        mockMvc.perform(get("/admin/wedstrijden"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    // fout wachtwoord → redirect naar /login?error
    @Test
    void testWrongPassword() throws Exception {
        String encoded = new BCryptPasswordEncoder().encode("correctPassword");
        when(userService.loadUserByUsername("someUser"))
                .thenReturn(User.withUsername("someUser")
                        .password(encoded)
                        .roles("USER")
                        .build());

        mockMvc.perform(formLogin("/login")
                        .user("username", "someUser")
                        .password("password", "wrongPassword"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/login?error"));
    }

    // juist wachtwoord → redirect naar /wedstrijden
    @Test
    void testCorrectPassword() throws Exception {
        String encoded = new BCryptPasswordEncoder().encode("correctPassword");
        when(userService.loadUserByUsername("someUser"))
                .thenReturn(User.withUsername("someUser")
                        .password(encoded)
                        .roles("USER")
                        .build());

        mockMvc.perform(formLogin("/login")
                        .user("username", "someUser")
                        .password("password", "correctPassword"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/wedstrijden"));
    }

    // enkel voor admin -------------------------------------------------------

    // geen toegang tot /admin/**
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void testUserGeenToegangTotAdmin() throws Exception {
        mockMvc.perform(get("/admin/wedstrijden"))
                .andExpect(status().isForbidden());
    }

    // wel toegang tot /admin/**
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testAdminHeeftToegangTotAdmin() throws Exception {
        when(wedstrijdService.getAlleWedstrijden()).thenReturn(List.of());

        mockMvc.perform(get("/admin/wedstrijden"))
                .andExpect(status().isOk());
    }

    // API publiek toegankelijk (geen login vereist)
    @Test
    void testApiPubliekToegankelijk() throws Exception {
        when(wedstrijdService.getAllWedstrijden()).thenReturn(List.of());

        mockMvc.perform(get("/api/wedstrijden"))
                .andExpect(status().isOk());
    }
}