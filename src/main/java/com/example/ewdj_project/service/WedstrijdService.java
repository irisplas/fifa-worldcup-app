package com.example.ewdj_project.service;

import com.example.ewdj_project.domein.Wedstrijd;
import com.example.ewdj_project.exception.DubbeleWedstrijdException;
import com.example.ewdj_project.exception.WedstrijdNotFoundException;
import com.example.ewdj_project.repository.WedstrijdRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class WedstrijdService {

    private final WedstrijdRepository wedstrijdRepository;
    private final PrognoseService prognoseService;

    public List<Wedstrijd> getAlleWedstrijden() {
        return wedstrijdRepository.findAllByOrderByDatumAsc();
    }

    public List<Wedstrijd> getAllWedstrijden() {
        return wedstrijdRepository.findAllByOrderByDatumAsc();
    }

    public List<Wedstrijd> getWedstrijdenByDatum(LocalDate datum) {
        LocalDateTime start = datum.atStartOfDay();
        LocalDateTime einde = datum.plusDays(1).atStartOfDay();
        return wedstrijdRepository.findByDatumBetween(start, einde);
    }

    public Optional<Wedstrijd> getWedstrijdById(Long id) {
        return wedstrijdRepository.findById(id);
    }

    public Wedstrijd getWedstrijdByIdOrThrow(Long id) {
        return wedstrijdRepository.findById(id)
                .orElseThrow(() -> new WedstrijdNotFoundException(id));
    }

    public void wedstrijdToevoegen(String landA, String landB, LocalDateTime datum,
                                   String stad, String stadion, String stadiumCode) {
        if (wedstrijdRepository.existsByDatumAndStadAndStadion(datum, stad, stadion)) {
            throw new DubbeleWedstrijdException();
        }
        Wedstrijd w = new Wedstrijd(landA, landB, datum, stad, stadion, stadiumCode);
        wedstrijdRepository.save(w);
    }

    public void wedstrijdBewerken(Long id, String landA, String landB, LocalDateTime datum,
                                  String stad, String stadion, String stadiumCode) {
        if (wedstrijdRepository.existsByDatumAndStadAndStadion(datum, stad, stadion)) {
            throw new DubbeleWedstrijdException();
        }
        Wedstrijd w = getWedstrijdByIdOrThrow(id);
        w.bewerk(landA, landB, datum, stad, stadion, stadiumCode);
    }

    public void officieleScoreIngeven(Long wedstrijdId, int scoreA, int scoreB) {
        wedstrijdRepository.findById(wedstrijdId).ifPresent(w -> {
            w.setOfficieleScore(scoreA, scoreB);
        });
        prognoseService.herberekenScoresVoorWedstrijd(wedstrijdId);
    }

    public void wedstrijdVerwijderen(Long id) {
        wedstrijdRepository.deleteById(id);
    }
}