package com.smile.restaurant_support_ai.client;

import java.util.List;

public record MealSearchResponseDTO(
        List<MealSummaryDTO> meals
) {

}


