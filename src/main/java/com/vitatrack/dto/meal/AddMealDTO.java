package com.vitatrack.dto.meal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AddMealDTO {
    @NotNull
    private Long foodId;

    @NotBlank
    private String mealType;   // breakfast | lunch | dinner | snack

    @NotNull @Positive
    private Double quantity;   // grams

    private String unit = "g";

    private LocalDate date;    // defaults to today on server if null

    private boolean addedViaAi = false;
}
