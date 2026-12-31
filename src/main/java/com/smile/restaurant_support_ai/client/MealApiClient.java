package com.smile.restaurant_support_ai.client;


import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class MealApiClient {

  private final  RestClient restClient;

    public MealApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public String searchMeals(String query) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search.php")
                        .queryParam("s", query)
                        .build())
                .retrieve()
                .body(String.class);
    }
}
