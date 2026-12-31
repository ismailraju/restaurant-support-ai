package com.smile.restaurant_support_ai.client;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class RestaurantApiClient {

    private final RestClient restClient;

    public RestaurantApiClient() {
        this.restClient = RestClient.builder()
                .baseUrl("https://overpass-api.de")
                .defaultHeader(
                        HttpHeaders.USER_AGENT,
                        "HopOnRestaurantSupport/1.0 (learning project)"
                )
                .build();
    }

    public String searchRestaurants(
            double south,
            double west,
            double north,
            double east
    ) {
        String query = """
            [out:json];
            node["amenity"="restaurant"]
            (%f,%f,%f,%f);
            out center tags;
            """.formatted(south, west, north, east);

        return restClient.post()
                .uri("/api/interpreter")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body("data=" + URLEncoder.encode(
                        query, StandardCharsets.UTF_8
                ))
                .retrieve()
                .body(String.class);
    }
}