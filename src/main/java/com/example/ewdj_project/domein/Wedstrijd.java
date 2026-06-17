package com.example.ewdj_project.domein;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "wedstrijden")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(exclude = "id")
public class Wedstrijd {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //   @Getter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false)
    private String landA;

    @Column(nullable = false)
    private String landB;

    @Column(nullable = false)
    private LocalDateTime datum;

    @Column(nullable = false)
    private String stad;

    @Column(nullable = false)
    private String stadion;

    @Column(length = 4)
    private String stadiumCode;

    private int checksum;

    private Integer scoreA;
    private Integer scoreB;

    @OneToMany(mappedBy = "wedstrijd", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Prognose> prognoses = new ArrayList<>();

    public Wedstrijd(String landA, String landB, LocalDateTime datum,
                     String stad, String stadion, String stadiumCode) {
        this.landA = landA;
        this.landB = landB;
        this.datum = datum;
        this.stad = stad;
        this.stadion = stadion;
        this.stadiumCode = stadiumCode;
        this.checksum = Integer.parseInt(stadiumCode) % 97;
    }


    public void bewerk(String landA, String landB, LocalDateTime datum,
                       String stad, String stadion, String stadiumCode) {
        this.landA = landA;
        this.landB = landB;
        this.datum = datum;
        this.stad = stad;
        this.stadion = stadion;
        this.stadiumCode = stadiumCode;
        this.checksum = Integer.parseInt(stadiumCode) % 97;
    }

    public void setOfficieleScore(int scoreA, int scoreB) {
        this.scoreA = scoreA;
        this.scoreB = scoreB;
    }

    public boolean isGespeeld() {
        return scoreA != null && scoreB != null;
    }

    @Override
    public String toString() {
        return "%s - %s op %s".formatted(landA, landB, datum);
    }
}