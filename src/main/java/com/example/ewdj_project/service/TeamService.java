package com.example.ewdj_project.service;

import com.example.ewdj_project.domein.Team;
import com.example.ewdj_project.domein.TeamLid;
import com.example.ewdj_project.domein.User;
import com.example.ewdj_project.dto.TeamRankingDTO;
import com.example.ewdj_project.repository.TeamLidRepository;
import com.example.ewdj_project.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamLidRepository teamLidRepository;

    private String genereerInviteCode() {
        return UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase();
    }

    public boolean teamNaamBestaatAl(String teamNaam) {
        return teamRepository.existsByTeamNaam(teamNaam);
    }

    public boolean isGebruikerInEenTeam(Long userId) {
        return !teamLidRepository.findByUserId(userId).isEmpty();
    }

    public Team teamAanmaken(String teamNaam, User eigenaar) {
        String code = genereerInviteCode();
        Team team = new Team(teamNaam, eigenaar, code);
        teamRepository.save(team);

        TeamLid eigenaarLid = new TeamLid(eigenaar, team);
        teamLidRepository.save(eigenaarLid);

        return team;
    }

    public void hergenereerCode(Long teamId) {
        teamRepository.findById(teamId).ifPresent(team -> {
            team.setInviteCode(genereerInviteCode());
        });
    }

    public boolean aansluiten(String inviteCode, User user) {
        Optional<Team> teamOpt = teamRepository.findByInviteCode(inviteCode);
        if (teamOpt.isEmpty()) {
            return false;
        }

        Team team = teamOpt.get();

        boolean alLid = teamLidRepository.existsByUserIdAndTeamId(user.getId(), team.getId());
        if (alLid) {
            return false;
        }

        TeamLid nieuwLid = new TeamLid(user, team);
        teamLidRepository.save(nieuwLid);
        return true;
    }

    public Optional<Team> getTeamById(Long id) {
        return teamRepository.findById(id);
    }

    public List<Team> getTeamsVanGebruiker(Long userId) {
        return teamLidRepository.findByUserId(userId)
                .stream()
                .map(TeamLid::getTeam)
                .toList();
    }

    public List<TeamRankingDTO> getTop10Teams() {
        return teamRepository.findAllTeamRankingsTop10()
                .stream()
                .limit(10)
                .toList();
    }

    public void lidVerwijderen(Long teamLidId) {
        teamLidRepository.deleteById(teamLidId);
    }

    public List<TeamLid> getTeamLeden(Long teamId) {
        return teamLidRepository.findByTeamId(teamId);
    }


    public void teamVerlaten(Long teamId, Long userId) {
        teamLidRepository.findByUserId(userId).stream()
                .filter(lid -> lid.getTeam().getId().equals(teamId))
                .findFirst()
                .ifPresent(lid -> teamLidRepository.deleteById(lid.getId()));
    }


    public void teamVerwijderen(Long teamId) {
        // TeamLid-records worden automatisch verwijderd via CascadeType.ALL + orphanRemoval
        teamRepository.deleteById(teamId);
    }
}