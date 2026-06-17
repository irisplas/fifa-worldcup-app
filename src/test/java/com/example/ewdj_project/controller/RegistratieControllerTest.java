package com.example.ewdj_project.controller;

import com.example.ewdj_project.config.SecurityConfig;
import com.example.ewdj_project.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = RegistratieController.class,
        excludeAutoConfiguration = UserDetailsServiceAutoConfiguration.class
)
@Import(SecurityConfig.class)
public class RegistratieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void testRegistratieGet() throws Exception {
        mockMvc.perform(get("/registreer"))
                .andExpect(status().isOk())
                .andExpect(view().name("registreer"))
                .andExpect(model().attributeExists("registratieDTO"));
    }

    @Test
    void testRegistratiePostSucces() throws Exception {
        when(userService.usernameBestaatAl("iris123")).thenReturn(false);
        when(userService.emailBestaatAl("iris@test.be")).thenReturn(false);
        when(userService.loadUserByUsername("iris123"))
                .thenReturn(User.withUsername("iris123")
                        .password("{noop}test1234")
                        .roles("USER")
                        .build());

        mockMvc.perform(post("/registreer")
                        .with(csrf())
                        .param("username", "iris123")
                        .param("email", "iris@test.be")
                        .param("password", "test1234")
                        .param("confirmPassword", "test1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wedstrijden"));

        verify(userService).usernameBestaatAl("iris123");
        verify(userService).emailBestaatAl("iris@test.be");
        verify(userService).registreer("iris123", "iris@test.be", "test1234");
    }

    @Test
    void testRegistratiePostUsernameBestaatAl() throws Exception {
        when(userService.usernameBestaatAl("iris123")).thenReturn(true);

        mockMvc.perform(post("/registreer")
                        .with(csrf())
                        .param("username", "iris123")
                        .param("email", "iris@test.be")
                        .param("password", "test1234")
                        .param("confirmPassword", "test1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("registreer"))
                .andExpect(model().attributeHasFieldErrors("registratieDTO", "username"));

        verify(userService).usernameBestaatAl("iris123");
        verify(userService, never()).registreer(anyString(), anyString(), anyString());
    }

    @Test
    void testRegistratiePostEmailBestaatAl() throws Exception {
        when(userService.usernameBestaatAl("iris123")).thenReturn(false);
        when(userService.emailBestaatAl("iris@test.be")).thenReturn(true);

        mockMvc.perform(post("/registreer")
                        .with(csrf())
                        .param("username", "iris123")
                        .param("email", "iris@test.be")
                        .param("password", "test1234")
                        .param("confirmPassword", "test1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("registreer"))
                .andExpect(model().attributeHasFieldErrors("registratieDTO", "email"));

        verify(userService).emailBestaatAl("iris@test.be");
        verify(userService, never()).registreer(anyString(), anyString(), anyString());
    }
}