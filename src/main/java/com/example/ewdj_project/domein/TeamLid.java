package com.example.ewdj_project.domein;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "teamleden")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(exclude = "id")
public class TeamLid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //@Getter(AccessLevel.NONE)
    private Long id;

    //owning side
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    //owning side
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    private int score;

    public TeamLid(User user, Team team) {
        this.user = user;
        this.team = team;
        this.score = 0;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int punten) {
        this.score += punten;
    }

    @Override
    public String toString() {
        return "%s in team %s (score: %d)".formatted(user.getUsername(), team.getTeamNaam(), score);
    }
}