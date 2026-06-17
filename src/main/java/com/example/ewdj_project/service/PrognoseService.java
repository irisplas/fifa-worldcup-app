package com.example.ewdj_project.service;

import com.example.ewdj_project.domein.Prognose;
import com.example.ewdj_project.domein.Team;
import com.example.ewdj_project.domein.TeamLid;
import com.example.ewdj_project.domein.User;
import com.example.ewdj_project.domein.Wedstrijd;
import com.example.ewdj_project.dto.PrognoseDTO;
import com.example.ewdj_project.repository.PrognoseRepository;
import com.example.ewdj_project.repository.TeamLidRepository;
import com.example.ewdj_project.repository.TeamRepository;
import com.example.ewdj_project.repository.UserRepository;
import com.example.ewdj_project.repository.WedstrijdRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PrognoseService {

    private final PrognoseRepository prognoseRepository;
    private final UserRepository userRepository;
    private final WedstrijdRepository wedstrijdRepository;
    private final TeamLidRepository teamLidRepository;
    private final TeamRepository teamRepository;

    // X, Y, B, C worden ingelezen uit messages.properties (resource bundle)
    @Value("${score.exact}")
    private int puntenExact;          //punten voor exacte uitslag

    @Value("${score.winnaar}")
    private int puntenWinnaar;        //punten voor juiste winnaar of gelijkspel

    @Value("${score.bonus.enige.exact}")
    private int bonusEnigeExact;      //bonus als enige in team met exacte score

    @Value("${score.bonus.enige.winnaar}")
    private int bonusEnigeWinnaar;    //bonus als enige in team met juiste winnaar



    public Optional<Prognose> getPrognose(Long userId, Long wedstrijdId) {
        return prognoseRepository.findByUserIdAndWedstrijdId(userId, wedstrijdId);
    }

    public Optional<Wedstrijd> getWedstrijd(Long id) {
        return wedstrijdRepository.findById(id);
    }

    public PrognoseDTO createDto(Long userId, Long wedstrijdId, Prognose bestaande) {
        if (bestaande == null) return new PrognoseDTO(wedstrijdId, 0, 0);
        return new PrognoseDTO(wedstrijdId, bestaande.getVoorspeldA(), bestaande.getVoorspeldB());
    }

    public void opslaanOfAanpassen(Long userId, Long wedstrijdId, int voorspeldA, int voorspeldB) {
        User user = userRepository.findById(userId).orElseThrow();
        Wedstrijd wedstrijd = wedstrijdRepository.findById(wedstrijdId).orElseThrow();
        Prognose prognose = prognoseRepository.findByUserIdAndWedstrijdId(userId, wedstrijdId)
                .orElseGet(() -> new Prognose(user, wedstrijd, voorspeldA, voorspeldB));
        prognose.updateVoorspelling(voorspeldA, voorspeldB);
        prognoseRepository.save(prognose);
        herberekenScoresVoorWedstrijd(wedstrijdId);
    }

    public List<Prognose> getPrognosesVanUser(Long userId) {
        return prognoseRepository.findByUserId(userId);
    }

    public List<Prognose> getPrognosesVoorWedstrijd(Long wedstrijdId) {
        return prognoseRepository.findByWedstrijdId(wedstrijdId);
    }


    public void herberekenScoresVoorWedstrijd(Long wedstrijdId) {
        Wedstrijd w = wedstrijdRepository.findById(wedstrijdId).orElseThrow();
        if (!w.isGespeeld()) return;

        List<Prognose> prognoses = prognoseRepository.findByWedstrijdId(wedstrijdId);

        //basispunten
        for (Prognose p : prognoses) {
            p.setPunten(berekenBasisPunten(w, p));
        }

        //bonuspunten per team
        List<Long> betrokkenTeamIds = prognoses.stream()
                .flatMap(p -> teamLidRepository.findByUserId(p.getUser().getId()).stream())
                .map(lid -> lid.getTeam().getId())
                .distinct()
                .toList();

        for (Long teamId : betrokkenTeamIds) {
            voegBonuspuntenToeVoorTeam(teamId, w, prognoses);
        }

        //teamscore volledig herberekenen
        herberekenAlleTeamScores();
    }



    private int berekenBasisPunten(Wedstrijd w, Prognose p) {
        if (w.getScoreA() == null || w.getScoreB() == null) return 0;

        if (p.getVoorspeldA() == w.getScoreA() && p.getVoorspeldB() == w.getScoreB()) {
            return puntenExact;
        }
        if (Integer.signum(p.getVoorspeldA() - p.getVoorspeldB())
                == Integer.signum(w.getScoreA() - w.getScoreB())) {
            return puntenWinnaar;
        }
        return 0;
    }


    private void voegBonuspuntenToeVoorTeam(Long teamId, Wedstrijd w,
                                            List<Prognose> allePrognoses) {
        List<Long> teamUserIds = teamLidRepository.findByTeamId(teamId)
                .stream()
                .map(lid -> lid.getUser().getId())
                .toList();

        List<Prognose> teamPrognoses = allePrognoses.stream()
                .filter(p -> teamUserIds.contains(p.getUser().getId()))
                .toList();

        if (teamPrognoses.isEmpty()) return;

        long aantalExact = teamPrognoses.stream()
                .filter(p -> p.getVoorspeldA() == w.getScoreA()
                        && p.getVoorspeldB() == w.getScoreB())
                .count();

        long aantalWinnaar = teamPrognoses.stream()
                .filter(p -> !(p.getVoorspeldA() == w.getScoreA()
                        && p.getVoorspeldB() == w.getScoreB()))
                .filter(p -> Integer.signum(p.getVoorspeldA() - p.getVoorspeldB())
                        == Integer.signum(w.getScoreA() - w.getScoreB()))
                .count();

        for (Prognose p : teamPrognoses) {
            boolean heeftExact = p.getVoorspeldA() == w.getScoreA()
                    && p.getVoorspeldB() == w.getScoreB();
            boolean heeftWinnaar = !heeftExact
                    && Integer.signum(p.getVoorspeldA() - p.getVoorspeldB())
                    == Integer.signum(w.getScoreA() - w.getScoreB());

            if (heeftExact && aantalExact == 1) {
                p.setPunten(p.getPunten() + bonusEnigeExact);   // +B
            }
            if (heeftWinnaar && aantalWinnaar == 1) {
                p.setPunten(p.getPunten() + bonusEnigeWinnaar); // +C
            }
        }
    }


    private void herberekenAlleTeamScores() {
        List<TeamLid> alleTeamleden = teamLidRepository.findAll();
        for (TeamLid lid : alleTeamleden) {
            int totaal = prognoseRepository.findByUserId(lid.getUser().getId())
                    .stream()
                    .mapToInt(Prognose::getPunten)
                    .sum();
            lid.setScore(totaal);
        }

        List<Team> alleTeams = teamRepository.findAll();
        for (Team team : alleTeams) {
            int teamTotaal = teamLidRepository.findByTeamId(team.getId())
                    .stream()
                    .mapToInt(TeamLid::getScore)
                    .sum();
            team.setTotaalScore(teamTotaal);
            teamRepository.save(team);
        }
    }
}
