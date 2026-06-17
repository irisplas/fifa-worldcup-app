package com.example.ewdj_project.controller;

import com.example.ewdj_project.dto.response.WedstrijdRestDTO;
import com.example.ewdj_project.exception.WedstrijdNotFoundException;
import com.example.ewdj_project.service.WedstrijdService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wedstrijden")
public class WedstrijdRestController {

    private final WedstrijdService wedstrijdService;


    @GetMapping("/datum/{datum}")
    public List<WedstrijdRestDTO> getWedstrijdenByDatum(
            @PathVariable String datum) {
        LocalDate date = LocalDate.parse(datum);
        return wedstrijdService.getWedstrijdenByDatum(date)
                .stream()
                .map(w -> new WedstrijdRestDTO(
                        w.getId(), w.getLandA(), w.getLandB(),
                        w.getDatum(), w.getStad(), w.getStadion(), 0))
                .toList();
    }


    @GetMapping("/{id}/capaciteit")
    public WedstrijdRestDTO getStadionCapaciteit(@PathVariable Long id) {
        var wedstrijd = wedstrijdService.getWedstrijdByIdOrThrow(id);
        // capaciteit simuleren via stadiumCode
        int capaciteit = Integer.parseInt(wedstrijd.getStadiumCode()) * 1000;
        return new WedstrijdRestDTO(
                wedstrijd.getId(), wedstrijd.getLandA(), wedstrijd.getLandB(),
                wedstrijd.getDatum(), wedstrijd.getStad(),
                wedstrijd.getStadion(), capaciteit);
    }

    // alle wedstrijden
    @GetMapping
    public List<WedstrijdRestDTO> getAllWedstrijden() {
        return wedstrijdService.getAllWedstrijden()
                .stream()
                .map(w -> new WedstrijdRestDTO(
                        w.getId(), w.getLandA(), w.getLandB(),
                        w.getDatum(), w.getStad(), w.getStadion(), 0))
                .toList();
    }

    // één wedstrijd op id
    @GetMapping("/{id}")
    public WedstrijdRestDTO getWedstrijd(@PathVariable Long id) {
        var w = wedstrijdService.getWedstrijdByIdOrThrow(id);
        return new WedstrijdRestDTO(
                w.getId(), w.getLandA(), w.getLandB(),
                w.getDatum(), w.getStad(), w.getStadion(), 0);
    }
}