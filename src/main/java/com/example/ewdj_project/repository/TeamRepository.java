package com.example.ewdj_project.repository;

import com.example.ewdj_project.domein.Team;
import com.example.ewdj_project.dto.TeamRankingDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    Optional<Team> findByInviteCode(String inviteCode);
    boolean existsByTeamNaam(String teamNaam);
   // List<Team> findTop10ByOrderByTotaalScoreDesc();
    List<Team> findByEigenaarId(Long userId);

    @Query("""
        SELECT new com.example.ewdj_project.dto.TeamRankingDTO(
            t.id,
            t.teamNaam,
            t.totaalScore,
            COALESCE(COUNT(l.id), 0)
        )
        FROM Team t
        LEFT JOIN t.leden l
        GROUP BY t.id, t.teamNaam, t.totaalScore
        ORDER BY t.totaalScore DESC
    """)
    List<TeamRankingDTO> findAllTeamRankingsTop10();
}
