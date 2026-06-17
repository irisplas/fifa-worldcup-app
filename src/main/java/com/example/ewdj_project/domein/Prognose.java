package com.example.ewdj_project.domein;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "prognoses",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "wedstrijd_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(exclude = "id")
public class Prognose {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter(AccessLevel.NONE)
    private Long id;

    //owning side
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    //owning side
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wedstrijd_id", nullable = false)
    private Wedstrijd wedstrijd;

    @Column(nullable = false)
    private int voorspeldA;

    @Column(nullable = false)
    private int voorspeldB;

    private int punten;

    public Prognose(User user, Wedstrijd wedstrijd, int voorspeldA, int voorspeldB) {
        this.user = user;
        this.wedstrijd = wedstrijd;
        this.voorspeldA = voorspeldA;
        this.voorspeldB = voorspeldB;
        this.punten = 0;
    }

    public void updateVoorspelling(int voorspeldA, int voorspeldB) {
        this.voorspeldA = voorspeldA;
        this.voorspeldB = voorspeldB;
    }

    public void setPunten(int punten) {
        this.punten = punten;
    }

    @Override
    public String toString() {
        return "%s voorspelt %d-%d (punten: %d)".formatted(
                user.getUsername(), voorspeldA, voorspeldB, punten);
    }
}