package com.smile.restaurant_support_ai.service;

import com.smile.restaurant_support_ai.client.MealApiClient;
import com.smile.restaurant_support_ai.client.MealSearchResponseDTO;
import org.springframework.stereotype.Service;

@Service
public class MealService {

    private final MealApiClient mealApiClient;

    public MealService(MealApiClient mealApiClient) {
        this.mealApiClient = mealApiClient;
    }

    public MealSearchResponseDTO searchMeals(String ingredient) {
        return mealApiClient.searchMeals(ingredient);
    }
}