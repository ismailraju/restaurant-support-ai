package com.smile.restaurant_support_ai.tools;

import com.smile.restaurant_support_ai.service.MealService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MealTools {

    private final MealService mealService;

    public MealTools(MealService mealService) {
        this.mealService = mealService;
    }

    @Tool(description =
            "Search meal recipes by meal name. " +
                    "Use this tool when the customer asks " +
                    "about dishes, ingredients or recipes.Return First 1 meal.")
    public String searchMeals(String mealName) {

        log.info("[TOOL] Searching meal recipes: {}", mealName);
        return mealService.searchMeals(mealName);
    }
}