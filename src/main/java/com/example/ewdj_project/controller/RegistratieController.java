package com.example.ewdj_project.controller;

import com.example.ewdj_project.dto.RegistratieDTO;
import com.example.ewdj_project.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/registreer")
@Slf4j
public class RegistratieController {

    private final UserService userService;

    @GetMapping
    public String showRegistratieForm(RegistratieDTO registratieDTO) {
        log.info("GET /registreer - showing registration form");
        return "registreer";
    }

    @PostMapping
    public String verwerkRegistratie(@Valid RegistratieDTO registratieDTO,
                                     BindingResult result,
                                     HttpServletRequest request) {



        if (!result.hasFieldErrors("password") && !result.hasFieldErrors("confirmPassword")
                && !registratieDTO.password().equals(registratieDTO.confirmPassword())) {
            result.rejectValue("confirmPassword", "passwords.mismatch",
                    "Wachtwoorden komen niet overeen");
        }

        if (!result.hasFieldErrors("username")
                && userService.usernameBestaatAl(registratieDTO.username())) {
            result.rejectValue("username", "username.bestaat.al",
                    "Deze gebruikersnaam is al in gebruik");
        }

        if (!result.hasFieldErrors("email")
                && userService.emailBestaatAl(registratieDTO.email())) {
            result.rejectValue("email", "email.bestaat.al",
                    "Dit e-mailadres is al in gebruik");
        }

        if (result.hasErrors()) {
            return "registreer";
        }

        userService.registreer(registratieDTO.username(), registratieDTO.email(), registratieDTO.password());


        UserDetails userDetails = userService.loadUserByUsername(registratieDTO.username());
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
        HttpSession session = request.getSession(true);
        session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());

        return "redirect:/wedstrijden";
    }
}