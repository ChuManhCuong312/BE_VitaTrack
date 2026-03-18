package com.vitatrack.dto.meal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MealResponse {
    private Long id;
    private Long foodId;
    private String foodName;
    private String mealType;
    private LocalDate date;
    private Double quantity;
    private String unit;
    private Double calories;
    private Double protein;
    private Double carbs;
    private Double fat;
    private LocalDateTime createdAt;
    private String time;          // formatted HH:mm for FE display
    private boolean addedViaAi;

    // Allergen warning if food contains user's listed allergens
    private boolean allergyWarning;
    private List<String> matchedAllergens;
}
