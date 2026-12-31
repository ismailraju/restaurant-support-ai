package com.smile.restaurant_support_ai.service;

import com.smile.restaurant_support_ai.dto.ChatResponse;
import com.smile.restaurant_support_ai.tools.CustomerDetailsTools;
import com.smile.restaurant_support_ai.tools.MealTools;
import com.smile.restaurant_support_ai.tools.OrderTools;
import com.smile.restaurant_support_ai.tools.RestaurantTools;
import jakarta.validation.ConstraintViolation;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import jakarta.validation.Validator;
import java.util.Set;

@Service
public class AssistantService {

    private final ChatClient chatClient;
    private final MealTools mealTools;
    private final RestaurantTools restaurantTools;
    private final OrderTools orderTools;
    private final CustomerDetailsTools customerDetailsTools;
    private final Validator validator;

    public AssistantService(
            ChatClient chatClient,
            MealTools mealTools,
            RestaurantTools restaurantTools,
            OrderTools orderTools, CustomerDetailsTools customerDetailsTools,
            Validator validator
    ) {
        this.chatClient = chatClient;
        this.mealTools = mealTools;
        this.restaurantTools = restaurantTools;
        this.orderTools = orderTools;
        this.customerDetailsTools = customerDetailsTools;
        this.validator = validator;
    }

    public ChatResponse chat(String message) {

        ChatResponse response = chatClient.prompt()
                .user(message)
                .tools(mealTools, restaurantTools, orderTools,customerDetailsTools)
                .call()
                .entity(ChatResponse.class);

        Set<ConstraintViolation<ChatResponse>> errors =
                validator.validate(response);

        if (!errors.isEmpty()) {
            throw new IllegalStateException(
                    "Invalid AI response"
            );
        }

        return response;
    }
}