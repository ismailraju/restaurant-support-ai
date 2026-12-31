package com.smile.restaurant_support_ai.tools;

import com.smile.restaurant_support_ai.client.RestaurantApiClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class RestaurantTools {

    private final RestaurantApiClient restaurantClient;

    public RestaurantTools(
            RestaurantApiClient restaurantClient
    ) {
        this.restaurantClient = restaurantClient;
    }

    @Tool(description =
            "Find restaurants in Dhaka using OpenStreetMap. " +
                    "Use this tool when customers ask for restaurants.return only one restaurant.")
    public String searchRestaurants() {

        return restaurantClient.searchRestaurants(
                23.70, 90.35, 23.90, 90.50
        );
    }
}