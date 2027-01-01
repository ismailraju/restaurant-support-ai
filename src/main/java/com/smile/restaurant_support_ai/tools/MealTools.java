package com.smile.restaurant_support_ai.tools;

import com.smile.restaurant_support_ai.client.MealSearchResponseDTO;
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
//
//    @Tool(description =
//            "Search meal recipes by meal name. " +
//                    "Use this tool when the customer asks " +
//                    "about dishes, ingredients or recipes.Return First 1 meal.")
//    public String searchMeals(String mealName) {
//
//        log.info("[TOOL] Searching meal recipes: {}", mealName);
//        return mealService.searchMeals(mealName);
//    }



    @Tool(
            name = "searchMeals",
            description = """
            Search for meals using a main ingredient.

            Use this tool when a customer asks:
            - What meals contain a particular ingredient?
            - What dishes can I make with chicken, beef, fish, etc.?
            - Show available meal or recipe options.

            Input:
            - ingredient: Main ingredient to search for.

            Returns:
            - Up to 5 matching meals.
            - Each meal includes mealId, mealName and imageUrl.

            Important:
            - Do not use this tool to retrieve full recipe instructions.
            - Use the mealId to retrieve complete meal details
              if a separate details tool is available.
            - Never invent meal information.
            """
    )
    public MealSearchResponseDTO searchMeals(String ingredient) {

        log.info("[TOOL] Searching meals by ingredient: {}", ingredient);

        return mealService.searchMeals(ingredient);
    }
}