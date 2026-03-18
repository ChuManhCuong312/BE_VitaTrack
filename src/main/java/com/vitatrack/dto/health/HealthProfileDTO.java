package com.vitatrack.dto.health;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class HealthProfileDTO {
    private Long id;
    private Double height;
    private Double weight;
    private Integer age;
    private String gender;
    private String activityLevel;
    private String goalType;
    private Double targetWeight;
    private Integer dailyCalorieGoal;
    private Integer dailyStepsGoal;
    private Integer dailyWaterGoal;
    private List<String> allergies;

    // Computed
    private Double bmi;
    private Double bmr;
    private Double tdee;
    private String bmiCategory;

    // Dashboard extras
    private List<WeightHistoryPoint> weightHistory;
    private Double calorieIntakeToday;
    private Double calorieBurnedToday;
    private Integer stepsToday;
    private Double waterToday;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class WeightHistoryPoint {
        private LocalDateTime recordedAt;
        private Double weight;
        private Double bmi;
    }
}
