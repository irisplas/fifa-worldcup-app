package com.example.ewdj_project.controller;

import com.example.ewdj_project.dto.WedstrijdDTO;
import com.example.ewdj_project.exception.DubbeleWedstrijdException;
import com.example.ewdj_project.service.WedstrijdService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/wedstrijden")
public class AdminWedstrijdController {

    private final WedstrijdService wedstrijdService;

    @GetMapping
    public String showAdminOverzicht(Model model) {
        model.addAttribute("wedstrijden", wedstrijdService.getAlleWedstrijden());
        return "admin/wedstrijden-overzicht";
    }


    @GetMapping("/toevoegen")
    public String showToevoegenForm(WedstrijdDTO wedstrijdDTO) {
        return "admin/wedstrijd-form";
    }

    @PostMapping("/toevoegen")
    public String verwerkToevoegen(@Valid WedstrijdDTO wedstrijdDTO, BindingResult result,
                                   RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "admin/wedstrijd-form";
        LocalDateTime datum = LocalDateTime.parse(wedstrijdDTO.datum());
        try {
            wedstrijdService.wedstrijdToevoegen( wedstrijdDTO.landA(), wedstrijdDTO.landB(), datum,
                    wedstrijdDTO.stad(), wedstrijdDTO.stadion(), wedstrijdDTO.stadiumCode());
        } catch (DubbeleWedstrijdException e) {
            result.reject("wedstrijd.dubbel", "Er bestaat al een wedstrijd op dit moment op deze locatie.");
            return "admin/wedstrijd-form";
        }

        redirectAttributes.addFlashAttribute("succesmelding",
                wedstrijdDTO.landA() + " vs " + wedstrijdDTO.landB() + " succesvol toegevoegd.");
        return "redirect:/admin/wedstrijden";
    }



    @GetMapping("/{id}/bewerken")
    public String showBewerkForm(@PathVariable Long id, Model model) {
        var wedstrijd = wedstrijdService.getWedstrijdByIdOrThrow(id);
        int verwachteChecksum = Integer.parseInt(wedstrijd.getStadiumCode()) % 97;
        WedstrijdDTO dto = new WedstrijdDTO(
                wedstrijd.getLandA(),
                wedstrijd.getLandB(),
                wedstrijd.getDatum().toString(),
                wedstrijd.getStad(),
                wedstrijd.getStadion(),
                wedstrijd.getStadiumCode(),
                String.valueOf(verwachteChecksum)
        );
        model.addAttribute("wedstrijdDTO", dto);
        model.addAttribute("bewerkId", id);
        return "admin/wedstrijd_bewerken_form";
    }

    @PostMapping("/{id}/bewerken")
    public String verwerkBewerken(@PathVariable Long id, @Valid WedstrijdDTO wedstrijdDTO, BindingResult result,
                                  Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("bewerkId", id);
            return "admin/wedstrijd_bewerken_form";
        }
        LocalDateTime datum = LocalDateTime.parse(wedstrijdDTO.datum());

        try {
            wedstrijdService.wedstrijdBewerken(
                    id, wedstrijdDTO.landA(), wedstrijdDTO.landB(), datum,
                    wedstrijdDTO.stad(), wedstrijdDTO.stadion(), wedstrijdDTO.stadiumCode());
        } catch (DubbeleWedstrijdException e) {
            model.addAttribute("bewerkId", id);
            result.reject("wedstrijd.dubbel", "Er bestaat al een wedstrijd op dit moment op deze locatie.");
            return "admin/wedstrijd_bewerken_form";
        }
        redirectAttributes.addFlashAttribute("succesmelding",
                wedstrijdDTO.landA() + " vs " + wedstrijdDTO.landB() + " succesvol gewijzigd.");
        return "redirect:/admin/wedstrijden";
    }



    @PostMapping("/{id}/score")
    public String verwerkScore(@PathVariable Long id, @RequestParam int scoreA,
                               @RequestParam int scoreB) {
        wedstrijdService.officieleScoreIngeven(id, scoreA, scoreB);
        return "redirect:/admin/wedstrijden";
    }

    @PostMapping("/{id}/verwijderen")
    public String verwijder(@PathVariable Long id) {
        wedstrijdService.wedstrijdVerwijderen(id);
        return "redirect:/admin/wedstrijden";
    }
}