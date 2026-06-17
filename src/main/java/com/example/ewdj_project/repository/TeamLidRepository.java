package com.example.ewdj_project.repository;

import com.example.ewdj_project.domein.TeamLid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamLidRepository extends JpaRepository<TeamLid, Long> {
    boolean existsByUserIdAndTeamId(Long userId, Long teamId);
    List<TeamLid> findByUserId(Long userId);
    List<TeamLid> findByTeamId(Long teamId);
    List<TeamLid> findByTeamIdOrderByScoreDesc(Long teamId);
    Optional<TeamLid> findFirstByTeamIdOrderByScoreDesc(Long teamId);
}
