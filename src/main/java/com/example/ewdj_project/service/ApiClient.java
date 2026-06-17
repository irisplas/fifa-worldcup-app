package com.example.ewdj_project.service;

import com.example.ewdj_project.dto.response.WedstrijdRestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ApiClient {

    private final WebClient webClient;
    private static final String API_PATH = "/api/wedstrijden";

    // Ophalen lijst wedstrijden van een datum (Reactive WebClient – Flux)
    public Flux<WedstrijdRestDTO> getWedstrijdenByDatum(String datum) {
        return webClient.get()
                .uri(API_PATH + "/datum/{datum}", datum)
                .retrieve()
                .bodyToFlux(WedstrijdRestDTO.class);
    }

    // Ophalen stadioncapaciteit (Reactive WebClient – Mono)
    public Mono<WedstrijdRestDTO> getStadionCapaciteit(Long id) {
        return webClient.get()
                .uri(API_PATH + "/{id}/capaciteit", id)
                .retrieve()
                .bodyToMono(WedstrijdRestDTO.class);
    }

    // Alle wedstrijden ophalen
    public Flux<WedstrijdRestDTO> getAllWedstrijden() {
        return webClient.get()
                .uri(API_PATH)
                .retrieve()
                .bodyToFlux(WedstrijdRestDTO.class);
    }
}