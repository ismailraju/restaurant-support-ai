package com.smile.restaurant_support_ai.tools;

import com.smile.restaurant_support_ai.client.RestaurantApiClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;



import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.boot.json.JsonParserFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestaurantTools {

    private static final double DHAKA_SOUTH = 23.70;
    private static final double DHAKA_WEST  = 90.35;
    private static final double DHAKA_NORTH = 23.90;
    private static final double DHAKA_EAST  = 90.50;

    private final RestaurantApiClient restaurantClient;

    @Tool(description = "Search for restaurants in Dhaka by name (e.g., 'KFC', 'Pizza Hut'). " +
            "Leave restaurantName empty to list general restaurants in Dhaka.")
    public String searchRestaurants(
            @ToolParam(description = "Optional restaurant or brand name to filter by", required = false)
            String restaurantName
    ) {
        log.info("[TOOL] Searching restaurants in Dhaka. Filter: '{}'", restaurantName);
        try {
            String rawJson = restaurantClient.searchRestaurants(
                    DHAKA_SOUTH, DHAKA_WEST, DHAKA_NORTH, DHAKA_EAST, restaurantName
            );
            return formatCompactResponse(rawJson);
        } catch (Exception e) {
            log.error("[TOOL] Failed to fetch restaurants from Overpass API", e);
            return "Restaurant search service is temporarily unavailable.";
        }
    }

    @SuppressWarnings("unchecked")
    private String formatCompactResponse(String rawJson) {
        Map<String, Object> root = JsonParserFactory.getJsonParser().parseMap(rawJson);
        List<Map<String, Object>> elements = (List<Map<String, Object>>) root.get("elements");

        if (elements == null || elements.isEmpty()) {
            return "No matching restaurants found in Dhaka.";
        }

        List<String> lines = new ArrayList<>();
        for (Map<String, Object> el : elements) {
            Map<String, Object> tags = (Map<String, Object>) el.get("tags");
            if (tags == null) continue;

            Object nameObj = tags.getOrDefault("name:en", tags.get("name"));
            if (nameObj == null || nameObj.toString().isBlank()) continue;

            StringBuilder entry = new StringBuilder("- ").append(nameObj);
            if (tags.containsKey("cuisine")) {
                entry.append(" (Cuisine: ").append(tags.get("cuisine")).append(")");
            }
            if (tags.containsKey("addr:street")) {
                entry.append(" | Street: ").append(tags.get("addr:street"));
            }
            if (tags.containsKey("opening_hours")) {
                entry.append(" | Hours: ").append(tags.get("opening_hours"));
            }
            entry.append(" | Location: ").append(el.get("lat")).append(", ").append(el.get("lon"));
            lines.add(entry.toString());
        }

        return lines.isEmpty()
                ? "No matching restaurants found in Dhaka."
                : String.join("\n", lines);
    }
}
