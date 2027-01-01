package com.smile.restaurant_support_ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChatResponse(

        @NotNull
        String intent,

        @NotBlank
        @Size(max = 1000)
        String answer,

        @NotNull
        Boolean requiresHuman,

        @NotNull
        Double   confidence

) {}