package com.example.ewdj_project.domein;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "teams")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(exclude = "id")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
   // @Getter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, unique = true)
    private String teamNaam;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "eigenaar_id", nullable = false)
    private User eigenaar;

    @Column(nullable = false, unique = true)
    private String inviteCode;

    private int totaalScore;

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TeamLid> leden = new ArrayList<>();

    public Team(String teamNaam, User eigenaar, String inviteCode) {
        this.teamNaam = teamNaam;
        this.eigenaar = eigenaar;
        this.inviteCode = inviteCode;
        this.totaalScore = 0;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public void setTotaalScore(int totaalScore) {
        this.totaalScore = totaalScore;
    }

    @Override
    public String toString() {
        return "%s (score: %d)".formatted(teamNaam, totaalScore);
    }
}