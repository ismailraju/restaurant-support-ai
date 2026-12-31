package com.smile.restaurant_support_ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {


    @Bean
    RestClient mealRestClient() {
        return RestClient.builder()
                .baseUrl(
                        "https://www.themealdb.com/api/json/v1/1"
                )
                .build();
    }
}
