package com.smile.restaurant_support_ai.client;


import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
public class MealApiClient {

    private final RestClient restClient;
    private final tools.jackson.databind.ObjectMapper objectMapper;

    public MealApiClient(RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    public MealSearchResponseDTO searchMeals(String ingredient) {

        MealSearchResponseDTO response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/filter.php")
                        .queryParam("i", ingredient)
                        .build())
                .retrieve()
                .body(MealSearchResponseDTO.class);

        if (response == null || response.meals() == null) {
            return new MealSearchResponseDTO(List.of());
        }

        return new MealSearchResponseDTO(
                response.meals().stream()
                        .limit(5)
                        .toList()
        );
    }
}
