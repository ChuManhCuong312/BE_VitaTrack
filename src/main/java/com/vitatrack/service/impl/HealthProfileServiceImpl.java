package com.vitatrack.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vitatrack.dto.health.HealthProfileDTO;
import com.vitatrack.entity.HealthProfile;
import com.vitatrack.entity.User;
import com.vitatrack.entity.WeightHistory;
import com.vitatrack.repository.*;
import com.vitatrack.service.HealthProfileService;
import com.vitatrack.utils.BMIUtil;
import com.vitatrack.utils.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class HealthProfileServiceImpl implements HealthProfileService {

    private final HealthProfileRepository healthProfileRepository;
    private final WeightHistoryRepository weightHistoryRepository;
    private final UserRepository userRepository;
    private final MealRepository mealRepository;
    private final ActivityRepository activityRepository;
    private final BMIUtil bmiUtil;
    private final DateUtil dateUtil;
    private final ObjectMapper objectMapper;

    @Value("${app.bmi-underweight-threshold}")
    private double bmiUnderweight;

    @Value("${app.bmi-obese-threshold}")
    private double bmiObese;

    // ── getMetrics ─────────────────────────────────────────────────────────

    @Override
    public HealthProfileDTO getMetrics(Long userId) {
        HealthProfile profile = getOrCreateProfile(userId);

        HealthProfileDTO dto = mapToDTO(profile);

        // Inject today's intake/burned for dashboard
        LocalDate today = LocalDate.now();
        dto.setCalorieIntakeToday(mealRepository.sumCaloriesByUserAndDate(userId, today));
        dto.setCalorieBurnedToday(activityRepository.sumCaloriesBurnedByUserAndDate(userId, today));

        return dto;
    }

    // ── saveMetrics ────────────────────────────────────────────────────────

    @Override
    public HealthProfileDTO saveMetrics(Long userId, Map<String, Object> data) {
        HealthProfile profile = getOrCreateProfile(userId);

        if (data.containsKey("height"))        profile.setHeight(toDouble(data.get("height")));
        if (data.containsKey("age"))           profile.setAge(toInt(data.get("age")));
        if (data.containsKey("gender"))        profile.setGender((String) data.get("gender"));
        if (data.containsKey("activityLevel")) profile.setActivityLevel((String) data.get("activityLevel"));

        // Weight update also records history
        if (data.containsKey("weight")) {
            double newWeight = toDouble(data.get("weight"));
            profile.setWeight(newWeight);

            if (profile.getHeight() != null) {
                double bmi = bmiUtil.calculateBMI(newWeight, profile.getHeight());
                profile.setBmi(bmi);

                WeightHistory wh = WeightHistory.builder()
                        .healthProfile(profile)
                        .weight(newWeight)
                        .bmi(bmi)
                        .recordedAt(LocalDateTime.now())
                        .build();
                weightHistoryRepository.save(wh);
            }
        }

        // Recalculate BMR/TDEE
        recalculateIndices(profile);
        healthProfileRepository.save(profile);
        return mapToDTO(profile);
    }

    // ── getMetricsHistory ─────────────────────────────────────────────────

    @Override
    public HealthProfileDTO getMetricsHistory(Long userId, String period) {
        HealthProfile profile = getOrCreateProfile(userId);
        LocalDateTime from = dateUtil.periodToStartDate(period).atStartOfDay();

        List<WeightHistory> history = healthProfileRepository.findWeightHistory(userId, from);
        HealthProfileDTO dto = mapToDTO(profile);
        dto.setWeightHistory(history.stream()
                .map(wh -> HealthProfileDTO.WeightHistoryPoint.builder()
                        .recordedAt(wh.getRecordedAt())
                        .weight(wh.getWeight())
                        .bmi(wh.getBmi())
                        .build())
                .collect(Collectors.toList()));
        return dto;
    }

    // ── getGoals ──────────────────────────────────────────────────────────

    @Override
    public HealthProfileDTO getGoals(Long userId) {
        return mapToDTO(getOrCreateProfile(userId));
    }

    // ── updateGoals ───────────────────────────────────────────────────────

    @Override
    public HealthProfileDTO updateGoals(Long userId, Map<String, Object> goals) {
        HealthProfile profile = getOrCreateProfile(userId);

        if (goals.containsKey("goalType"))        profile.setGoalType((String) goals.get("goalType"));
        if (goals.containsKey("targetWeight"))    profile.setTargetWeight(toDouble(goals.get("targetWeight")));
        if (goals.containsKey("dailyCalories"))   profile.setDailyCalorieGoal(toInt(goals.get("dailyCalories")));
        if (goals.containsKey("dailySteps"))      profile.setDailyStepsGoal(toInt(goals.get("dailySteps")));
        if (goals.containsKey("dailyWater"))      profile.setDailyWaterGoal(toInt(goals.get("dailyWater")));
        if (goals.containsKey("allergies")) {
            try {
                profile.setAllergies(objectMapper.writeValueAsString(goals.get("allergies")));
            } catch (Exception e) {
                log.warn("Could not serialize allergies");
            }
        }

        recalculateIndices(profile);
        healthProfileRepository.save(profile);
        return mapToDTO(profile);
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private HealthProfile getOrCreateProfile(Long userId) {
        return healthProfileRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId));
            HealthProfile p = HealthProfile.builder()
                    .user(user)
                    .dailyCalorieGoal(2000)
                    .dailyStepsGoal(10000)
                    .dailyWaterGoal(2000)
                    .build();
            return healthProfileRepository.save(p);
        });
    }

    private void recalculateIndices(HealthProfile p) {
        if (p.getWeight() != null && p.getHeight() != null) {
            double bmi = bmiUtil.calculateBMI(p.getWeight(), p.getHeight());
            p.setBmi(bmi);
        }
        if (p.getWeight() != null && p.getHeight() != null &&
            p.getAge() != null && p.getGender() != null) {
            double bmr = bmiUtil.calculateBMR(p.getWeight(), p.getHeight(), p.getAge(), p.getGender());
            p.setBmr(bmr);
            double tdee = bmiUtil.calculateTDEE(bmr, p.getActivityLevel());
            p.setTdee(tdee);
            if (p.getDailyCalorieGoal() == null || p.getGoalType() != null) {
                p.setDailyCalorieGoal(bmiUtil.calculateDailyCalorieGoal(tdee, p.getGoalType()));
            }
        }
    }

    private HealthProfileDTO mapToDTO(HealthProfile p) {
        List<String> allergies = List.of();
        if (p.getAllergies() != null) {
            try {
                allergies = objectMapper.readValue(p.getAllergies(), new TypeReference<>() {});
            } catch (Exception ignored) {}
        }

        return HealthProfileDTO.builder()
                .id(p.getId())
                .height(p.getHeight())
                .weight(p.getWeight())
                .age(p.getAge())
                .gender(p.getGender())
                .activityLevel(p.getActivityLevel())
                .goalType(p.getGoalType())
                .targetWeight(p.getTargetWeight())
                .dailyCalorieGoal(p.getDailyCalorieGoal())
                .dailyStepsGoal(p.getDailyStepsGoal())
                .dailyWaterGoal(p.getDailyWaterGoal())
                .allergies(allergies)
                .bmi(p.getBmi())
                .bmr(p.getBmr())
                .tdee(p.getTdee())
                .bmiCategory(p.getBmi() != null ? bmiUtil.getBMICategory(p.getBmi()) : null)
                .build();
    }

    private double toDouble(Object val) {
        if (val instanceof Number n) return n.doubleValue();
        return Double.parseDouble(val.toString());
    }

    private int toInt(Object val) {
        if (val instanceof Number n) return n.intValue();
        return Integer.parseInt(val.toString());
    }
}
