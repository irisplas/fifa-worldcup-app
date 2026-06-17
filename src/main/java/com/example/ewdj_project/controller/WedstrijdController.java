package com.example.ewdj_project.controller;

import com.example.ewdj_project.domein.Prognose;
import com.example.ewdj_project.domein.User;
import com.example.ewdj_project.domein.Wedstrijd;
import com.example.ewdj_project.dto.WedstrijdDTO;
import com.example.ewdj_project.dto.response.WedstrijdRestDTO;
import com.example.ewdj_project.service.ApiClient;
import com.example.ewdj_project.service.PrognoseService;
import com.example.ewdj_project.service.UserService;
import com.example.ewdj_project.service.WedstrijdService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/wedstrijden")
@Slf4j
public class WedstrijdController {

    private final WedstrijdService wedstrijdService;
    private final PrognoseService prognoseService;
    private final UserService userService;
    private final ApiClient apiClient;

    @GetMapping
    public String showWedstrijden(Model model,
                                  Authentication authentication,
                                  @RequestParam(required = false, defaultValue = "alle") String filter) {
        log.info("GET /wedstrijden - loading overview, filter={}", filter);

        List<Wedstrijd> wedstrijden = wedstrijdService.getAlleWedstrijden();

        // Prognose-info per wedstrijd (alleen voor ingelogde gebruikers)
        Map<Long, Boolean> heeftPrognoseMap = new HashMap<>();
        if (authentication != null && authentication.isAuthenticated()) {
            userService.getUserByUsername(authentication.getName()).ifPresent(user -> {
                List<Prognose> prognoses = prognoseService.getPrognosesVanUser(user.getId());
                for (Wedstrijd w : wedstrijden) {
                    boolean heeft = prognoses.stream()
                            .anyMatch(p -> p.getWedstrijd().getId().equals(w.getId()));
                    heeftPrognoseMap.put(w.getId(), heeft);
                }
            });
        }

        // Filteren
        List<Wedstrijd> gefilterd = switch (filter) {
            case "geen-prognose" -> wedstrijden.stream()
                    .filter(w -> !heeftPrognoseMap.getOrDefault(w.getId(), false))
                    .toList();
            case "met-prognose" -> wedstrijden.stream()
                    .filter(w -> heeftPrognoseMap.getOrDefault(w.getId(), false))
                    .toList();
            case "voltooid" -> wedstrijden.stream()
                    .filter(Wedstrijd::isGespeeld)
                    .toList();
            case "niet-voltooid" -> wedstrijden.stream()
                    .filter(w -> !w.isGespeeld())
                    .toList();
            default -> wedstrijden;
        };

        model.addAttribute("wedstrijden", gefilterd);
        model.addAttribute("heeftPrognoseMap", heeftPrognoseMap);
        model.addAttribute("huidigFilter", filter);
        model.addAttribute("isIngelogd", authentication != null && authentication.isAuthenticated());
        return "wedstrijden/overzicht";
    }

    @GetMapping("/{id}")
    public String showWedstrijdDetail(@PathVariable Long id, Model model,
                                      Authentication authentication,
                                      @RequestParam(required = false) String prognoseOpgeslagen) {
        log.info("GET /wedstrijden/{} - loading detail", id);
        wedstrijdService.getWedstrijdById(id).ifPresentOrElse(
                w -> {
                    model.addAttribute("wedstrijd", w);
                    log.debug("Wedstrijd {} found", id);

                    // Stadion capaciteit ophalen via REST API (WebClient)
                    try {
                        WedstrijdRestDTO restDTO = apiClient.getStadionCapaciteit(w.getId()).block();
                        if (restDTO != null) {
                            model.addAttribute("stadionCapaciteit", restDTO.getCapaciteit());
                            log.debug("Stadion capaciteit voor wedstrijd {}: {}", id, restDTO.getCapaciteit());
                        }
                    } catch (Exception e) {
                        log.warn("Kon stadion capaciteit niet ophalen voor wedstrijd {}: {}", id, e.getMessage());
                    }

                    // Prognose-info voor ingelogde gebruiker
                    if (authentication != null && authentication.isAuthenticated()) {
                        userService.getUserByUsername(authentication.getName()).ifPresent(user -> {
                            Optional<Prognose> prognose = prognoseService.getPrognose(user.getId(), w.getId());
                            model.addAttribute("heeftPrognose", prognose.isPresent());
                            prognose.ifPresent(p -> model.addAttribute("mijnPrognose", p));
                        });
                    }
                },
                () -> {
                    model.addAttribute("fout", "Wedstrijd niet gevonden");
                    log.warn("Wedstrijd {} not found", id);
                }
        );
        // Flash-melding na opslaan
        if (prognoseOpgeslagen != null) {
            model.addAttribute("prognoseOpgeslagen", true);
        }
        return "wedstrijden/detail";
    }




}