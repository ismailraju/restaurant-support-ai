package com.smile.restaurant_support_ai.client;
import com.fasterxml.jackson.annotation.JsonProperty;

public record MealSummaryDTO(
        @JsonProperty("idMeal")
        String mealId,

        @JsonProperty("strMeal")
        String mealName,

        @JsonProperty("strMealThumb")
        String imageUrl
) {
}


