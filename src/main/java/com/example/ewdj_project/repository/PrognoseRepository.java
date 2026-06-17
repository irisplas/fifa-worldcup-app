package com.example.ewdj_project.repository;

import com.example.ewdj_project.domein.Prognose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrognoseRepository extends JpaRepository<Prognose, Long> {

    Optional<Prognose> findByUserIdAndWedstrijdId(Long userId, Long wedstrijdId);

    List<Prognose> findByUserId(Long userId);

    List<Prognose> findByWedstrijdId(Long wedstrijdId);

}
