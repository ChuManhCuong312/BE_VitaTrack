package com.vitatrack.service.impl;

import com.vitatrack.repository.ActivityRepository;
import com.vitatrack.repository.HealthProfileRepository;
import com.vitatrack.repository.MealRepository;
import com.vitatrack.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final HealthProfileRepository healthProfileRepository;
    private final MealRepository mealRepository;
    private final ActivityRepository activityRepository;

    @Override
    public Map<String, Object> getDashboard(Long userId) {
        LocalDate today = LocalDate.now();
        double caloriesIn  = mealRepository.sumCaloriesByUserAndDate(userId, today);
        double caloriesOut = activityRepository.sumCaloriesBurnedByUserAndDate(userId, today);

        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("date",         today.toString());
        dashboard.put("caloriesIn",   caloriesIn);
        dashboard.put("caloriesOut",  caloriesOut);
        dashboard.put("calorieBalance", caloriesIn - caloriesOut);

        healthProfileRepository.findByUserId(userId).ifPresent(p -> {
            dashboard.put("bmi",              p.getBmi());
            dashboard.put("bmr",              p.getBmr());
            dashboard.put("tdee",             p.getTdee());
            dashboard.put("weight",           p.getWeight());
            dashboard.put("dailyCalorieGoal", p.getDailyCalorieGoal());
            dashboard.put("goalType",         p.getGoalType());

            if (p.getDailyCalorieGoal() != null && p.getDailyCalorieGoal() > 0) {
                double pct = caloriesIn / p.getDailyCalorieGoal() * 100;
                dashboard.put("calorieProgressPercent", Math.min(pct, 100));
                dashboard.put("calorieOverage", caloriesIn > p.getDailyCalorieGoal() * 1.2);
            }
        });

        return dashboard;
    }
}
