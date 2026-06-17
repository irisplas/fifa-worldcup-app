package com.example.ewdj_project.repository;

import com.example.ewdj_project.domein.Wedstrijd;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface WedstrijdRepository extends JpaRepository<Wedstrijd, Long> {

    List<Wedstrijd> findAllByOrderByDatumAsc();

    List<Wedstrijd> findByDatumBetween(LocalDateTime start, LocalDateTime einde);

    boolean existsByDatumAndStadAndStadion(LocalDateTime datum, String stad, String stadion);
}