package com.example.ewdj_project.service;

import com.example.ewdj_project.domein.TeamLid;
import com.example.ewdj_project.dto.SpelerRankingDTO;
import com.example.ewdj_project.repository.TeamLidRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TeamScorebordService {

    private final TeamLidRepository teamLidRepository;

    public List<SpelerRankingDTO> getScorebordVanTeam(Long teamId) {
        List<TeamLid> leden = teamLidRepository.findByTeamIdOrderByScoreDesc(teamId);

        List<SpelerRankingDTO> scorebord = new ArrayList<>();
        int rang = 1;

        for (TeamLid lid : leden) {
            scorebord.add(new SpelerRankingDTO(
                    lid.getUser().getId(),
                    lid.getUser().getUsername(),
                    lid.getScore(),
                    rang++
            ));
        }

        return scorebord;
    }

    public Optional<SpelerRankingDTO> getBesteSpelerVanTeam(Long teamId) {
        return teamLidRepository.findFirstByTeamIdOrderByScoreDesc(teamId)
                .map(lid -> new SpelerRankingDTO(
                        lid.getUser().getId(),
                        lid.getUser().getUsername(),
                        lid.getScore(),
                        1
                ));
    }
}
