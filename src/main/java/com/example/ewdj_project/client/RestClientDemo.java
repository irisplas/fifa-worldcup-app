package com.example.ewdj_project.client;

import com.example.ewdj_project.dto.response.WedstrijdRestDTO;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class RestClientDemo {

    private final String SERVER_URI = "http://localhost:8080/api/wedstrijden";

    private WebClient webClient = WebClient.builder()
            .baseUrl(SERVER_URI)
            .build();

    public RestClientDemo() throws Exception {

        System.out.println("\n------- GET ALL -------");
        getAllWedstrijden()
                .doOnNext(this::printData).blockLast();

        System.out.println("\n------- GET BY DATUM 2026-06-15 -------");
        getWedstrijdenByDatum("2026-06-15")
                .doOnNext(this::printData).blockLast();

        System.out.println("\n------- GET CAPACITEIT 1 -------");
        getCapaciteit("1")
                .doOnNext(this::printData)
                .doOnError(e -> System.out.println(e.getMessage()))
                .onErrorResume(e -> Mono.empty()).block();

        System.out.println("\n------- GET CAPACITEIT 9999 (niet gevonden) -------");
        getCapaciteit("9999")
                .doOnNext(this::printData)
                .doOnError(e -> System.out.println(e.getMessage()))
                .onErrorResume(e -> Mono.empty()).block();
    }

    private Flux<WedstrijdRestDTO> getAllWedstrijden() {
        return webClient.get()
                .retrieve()
                .bodyToFlux(WedstrijdRestDTO.class);
    }

    private Flux<WedstrijdRestDTO> getWedstrijdenByDatum(String datum) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/datum/{datum}").build(datum))
                .retrieve()
                .bodyToFlux(WedstrijdRestDTO.class);
    }

    private Mono<WedstrijdRestDTO> getCapaciteit(String id) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/{id}/capaciteit").build(id))
                .retrieve()
                .bodyToMono(WedstrijdRestDTO.class);
    }

    private void printData(WedstrijdRestDTO w) {
        System.out.printf("ID=%s, %s vs %s, %s, stadion=%s, capaciteit=%d%n",
                w.getId(), w.getLandA(), w.getLandB(),
                w.getDatum(), w.getStadion(), w.getCapaciteit());
    }
}