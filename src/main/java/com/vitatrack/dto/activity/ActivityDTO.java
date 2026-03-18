package com.vitatrack.dto.activity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ActivityDTO {
    @NotBlank
    private String type;          // walking | running | cycling | swimming | gym | …

    @NotNull @Positive
    private Integer duration;     // minutes

    private Double calories;      // optional – if null, server calculates via MET

    private Double distance;      // optional, meters

    private Integer stepsCount;   // optional

    private LocalDate date;       // defaults to today

    private String notes;
}
