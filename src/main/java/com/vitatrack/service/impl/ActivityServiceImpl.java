package com.vitatrack.service.impl;

import com.vitatrack.dto.activity.ActivityDTO;
import com.vitatrack.dto.activity.ActivityResponse;
import com.vitatrack.entity.ActivityLog;
import com.vitatrack.entity.User;
import com.vitatrack.repository.ActivityRepository;
import com.vitatrack.repository.HealthProfileRepository;
import com.vitatrack.repository.UserRepository;
import com.vitatrack.service.ActivityService;
import com.vitatrack.utils.CalorieUtil;
import com.vitatrack.utils.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ActivityServiceImpl implements ActivityService {

    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final CalorieUtil calorieUtil;
    private final DateUtil dateUtil;

    // ── getToday ──────────────────────────────────────────────────────────

    @Override
    public List<ActivityResponse> getToday(Long userId) {
        return activityRepository.findByUserIdAndDateOrderByCreatedAtAsc(userId, LocalDate.now())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── addActivity ───────────────────────────────────────────────────────

    @Override
    public ActivityResponse addActivity(Long userId, ActivityDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // If calories not provided, estimate via MET
        double caloriesBurned = dto.getCalories() != null ? dto.getCalories() :
                estimateCalories(userId, dto.getType(), dto.getDuration());

        ActivityLog log = ActivityLog.builder()
                .user(user)
                .activityType(dto.getType())
                .duration(dto.getDuration())
                .caloriesBurned(caloriesBurned)
                .distance(dto.getDistance())
                .stepsCount(dto.getStepsCount())
                .date(dto.getDate() != null ? dto.getDate() : LocalDate.now())
                .notes(dto.getNotes())
                .source("manual")
                .build();

        return toResponse(activityRepository.save(log));
    }

    // ── deleteActivity ────────────────────────────────────────────────────

    @Override
    public void deleteActivity(Long userId, Long activityId) {
        if (!activityRepository.existsByIdAndUserId(activityId, userId)) {
            throw new RuntimeException("Hoạt động không tồn tại hoặc không có quyền xóa.");
        }
        activityRepository.deleteById(activityId);
    }

    // ── getHistory ────────────────────────────────────────────────────────

    @Override
    public List<ActivityResponse> getHistory(Long userId, String from, String to) {
        LocalDate fromDate = from != null ? LocalDate.parse(from) : LocalDate.now().minusDays(30);
        LocalDate toDate   = to   != null ? LocalDate.parse(to)   : LocalDate.now();
        return activityRepository.findByUserIdAndDateBetweenOrderByDateAsc(userId, fromDate, toDate)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── syncWearable ──────────────────────────────────────────────────────

    @Override
    public Map<String, Object> syncWearable(Long userId, String device, String accessToken) {
        // Stub: In production, call Google Fit API using the accessToken
        // For now, return a success response with placeholder data
        log.info("Wearable sync requested: userId={}, device={}", userId, device);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", true);
        result.put("device", device);
        result.put("message", "Đồng bộ dữ liệu thành công (demo).");
        result.put("syncedDate", LocalDate.now().toString());
        result.put("steps", 0);
        result.put("caloriesBurned", 0);
        return result;
    }

    // ── getWearableStatus ─────────────────────────────────────────────────

    @Override
    public Map<String, Object> getWearableStatus(Long userId) {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("connected", false);
        status.put("device", null);
        status.put("lastSync", null);
        return status;
    }

    // ── getStats ──────────────────────────────────────────────────────────

    @Override
    public Map<String, Object> getStats(Long userId, String period) {
        LocalDate from = dateUtil.periodToStartDate(period);
        LocalDate to   = LocalDate.now();

        List<Object[]> rows = activityRepository.getDailyActivityStats(userId, from, to);
        List<Map<String, Object>> daily = rows.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("date",          r[0].toString());
            m.put("caloriesBurned", r[1]);
            m.put("steps",         r[2]);
            return m;
        }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("period", period);
        result.put("from",   from.toString());
        result.put("to",     to.toString());
        result.put("daily",  daily);
        return result;
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private double estimateCalories(Long userId, String type, int durationMinutes) {
        double weight = healthProfileRepository.findByUserId(userId)
                .map(hp -> hp.getWeight() != null ? hp.getWeight() : 70.0)
                .orElse(70.0);
        return calorieUtil.estimateCaloriesBurned(type, durationMinutes, weight);
    }

    private ActivityResponse toResponse(ActivityLog a) {
        return ActivityResponse.builder()
                .id(a.getId())
                .activityType(a.getActivityType())
                .duration(a.getDuration())
                .caloriesBurned(a.getCaloriesBurned())
                .distance(a.getDistance())
                .stepsCount(a.getStepsCount())
                .date(a.getDate())
                .notes(a.getNotes())
                .source(a.getSource())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
