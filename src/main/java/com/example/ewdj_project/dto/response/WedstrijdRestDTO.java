package com.example.ewdj_project.dto.response;

import com.example.ewdj_project.util.LocalDateTimeDeserializer;
import com.example.ewdj_project.util.LocalDateTimeSerializer;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@ToString
@JsonPropertyOrder({"id", "landA", "landB", "datum", "stad", "stadion", "capaciteit"})
public class WedstrijdRestDTO {

    private Long id;
    private String landA;
    private String landB;

    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime datum;

    private String stad;
    private String stadion;
    private int capaciteit;

    public WedstrijdRestDTO(Long id, String landA, String landB,
                            LocalDateTime datum, String stad,
                            String stadion, int capaciteit) {
        this.id = id;
        this.landA = landA;
        this.landB = landB;
        this.datum = datum;
        this.stad = stad;
        this.stadion = stadion;
        this.capaciteit = capaciteit;
    }
}