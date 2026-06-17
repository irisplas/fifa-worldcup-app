package com.example.ewdj_project.controller;

import com.example.ewdj_project.domein.Prognose;
import com.example.ewdj_project.domein.User;
import com.example.ewdj_project.dto.PrognoseDTO;
import com.example.ewdj_project.service.PrognoseService;
import com.example.ewdj_project.service.TeamService;
import com.example.ewdj_project.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/prognoses")
public class PrognoseController {

    private final PrognoseService prognoseService;
    private final UserService userService;
    private final TeamService teamService;

    // Scoringsregels uit messages.properties — tonen aan de gebruiker
    @Value("${score.exact}")
    private int puntenExact;

    @Value("${score.winnaar}")
    private int puntenWinnaar;

    @Value("${score.bonus.enige.exact}")
    private int bonusEnigeExact;

    @Value("${score.bonus.enige.winnaar}")
    private int bonusEnigeWinnaar;

    @GetMapping("/wedstrijd/{wedstrijdId}")
    public String showForm(@PathVariable Long wedstrijdId,
                           Authentication authentication,
                           Model model) {

        User gebruiker = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Gebruiker niet gevonden"));

        // Controleer of de gebruiker in een team zit
        boolean heeftTeam = teamService.isGebruikerInEenTeam(gebruiker.getId());
        if (!heeftTeam) {
            return "redirect:/teams/aanmaken?geenTeam";
        }

        var wedstrijd = prognoseService.getWedstrijd(wedstrijdId)
                .orElseThrow(() -> new IllegalArgumentException("Wedstrijd niet gevonden"));

        Optional<Prognose> bestaande = prognoseService.getPrognose(gebruiker.getId(), wedstrijdId);

        PrognoseDTO prognoseDTO = prognoseService.createDto(
                gebruiker.getId(),
                wedstrijdId,
                bestaande.orElse(null)
        );

        model.addAttribute("prognoseDTO", prognoseDTO);
        model.addAttribute("wedstrijd", wedstrijd);
        model.addAttribute("gebruiker", gebruiker);
        model.addAttribute("bestaandePrognose", bestaande.isPresent());

        // Scoringsregels meegeven voor weergave in formulier
        model.addAttribute("puntenExact", puntenExact);
        model.addAttribute("puntenWinnaar", puntenWinnaar);
        model.addAttribute("bonusEnigeExact", bonusEnigeExact);
        model.addAttribute("bonusEnigeWinnaar", bonusEnigeWinnaar);

        return "prognoses/form";
    }

    @PostMapping("/wedstrijd/{wedstrijdId}")
    public String verwerkForm(@PathVariable Long wedstrijdId,
                              Authentication authentication,
                              @Valid PrognoseDTO prognoseDTO,
                              BindingResult result,
                              Model model) {

        User gebruiker = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Gebruiker niet gevonden"));

        var wedstrijd = prognoseService.getWedstrijd(wedstrijdId)
                .orElseThrow(() -> new IllegalArgumentException("Wedstrijd niet gevonden"));

        if (wedstrijd.getDatum().minusHours(1).isBefore(LocalDateTime.now())) {
            result.reject("prognose.deadline", "Prognose aanpassen niet meer mogelijk.");
        }

        if (wedstrijd.isGespeeld()) {
            result.reject("wedstrijd.gespeeld",
                    "Voor een gespeelde wedstrijd kan je geen prognose meer invullen.");
        }

        if (result.hasErrors()) {
            model.addAttribute("wedstrijd", wedstrijd);
            model.addAttribute("gebruiker", gebruiker);
            model.addAttribute("bestaandePrognose",
                    prognoseService.getPrognose(gebruiker.getId(), wedstrijdId).isPresent());
            model.addAttribute("puntenExact", puntenExact);
            model.addAttribute("puntenWinnaar", puntenWinnaar);
            model.addAttribute("bonusEnigeExact", bonusEnigeExact);
            model.addAttribute("bonusEnigeWinnaar", bonusEnigeWinnaar);
            return "prognoses/form";
        }

        prognoseService.opslaanOfAanpassen(
                gebruiker.getId(),
                wedstrijdId,
                prognoseDTO.voorspeldA(),
                prognoseDTO.voorspeldB()
        );

        return "redirect:/wedstrijden/" + wedstrijdId + "?prognoseOpgeslagen";
    }
}