package com.vitatrack.service.impl;

import com.vitatrack.entity.HealthProfile;
import com.vitatrack.integration.OpenAIService;
import com.vitatrack.repository.ActivityRepository;
import com.vitatrack.repository.HealthProfileRepository;
import com.vitatrack.repository.MealRepository;
import com.vitatrack.service.AIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AIServiceImpl implements AIService {

    private final OpenAIService openAIService;
    private final HealthProfileRepository healthProfileRepository;
    private final MealRepository mealRepository;
    private final ActivityRepository activityRepository;

    /**
     * In-memory chat history store.
     * In production, persist to a ChatMessage entity/table.
     * Key: "userId:conversationId"
     */
    private final Map<String, List<Map<String, String>>> conversationStore = new ConcurrentHashMap<>();

    // ── sendMessage ───────────────────────────────────────────────────────

    @Override
    public Map<String, Object> sendMessage(Long userId, String message, String conversationId) {
        String convId = conversationId != null ? conversationId : UUID.randomUUID().toString();
        String key    = userId + ":" + convId;

        List<Map<String, String>> history = conversationStore.computeIfAbsent(key, k -> new ArrayList<>());
        history.add(Map.of("role", "user", "content", message));

        String systemPrompt = buildSystemPrompt(userId);
        String reply = openAIService.chatCompletion(systemPrompt, new ArrayList<>(history));

        history.add(Map.of("role", "assistant", "content", reply));

        // Keep last 20 messages to avoid token limits
        if (history.size() > 20) {
            history.subList(0, history.size() - 20).clear();
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("conversationId", convId);
        response.put("reply",          reply);
        response.put("role",           "assistant");
        response.put("timestamp",      LocalDateTime.now().toString());
        return response;
    }

    // ── getChatHistory ────────────────────────────────────────────────────

    @Override
    public List<Map<String, Object>> getChatHistory(Long userId, String conversationId) {
        String key = userId + ":" + conversationId;
        List<Map<String, String>> history = conversationStore.getOrDefault(key, List.of());

        return history.stream().map(m -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("role",      m.get("role"));
            item.put("content",   m.get("content"));
            item.put("timestamp", "");
            return item;
        }).toList();
    }

    // ── generateMealPlan ──────────────────────────────────────────────────

    @Override
    public Map<String, Object> generateMealPlan(Long userId, Map<String, Object> preferences) {
        HealthProfile profile = healthProfileRepository.findByUserId(userId).orElse(null);

        Map<String, Object> contextPrefs = new LinkedHashMap<>(preferences);
        if (profile != null) {
            contextPrefs.put("dailyCalorieGoal", profile.getDailyCalorieGoal());
            contextPrefs.put("goalType",         profile.getGoalType());
            contextPrefs.put("allergies",        profile.getAllergies());
        }

        // Today's remaining budget
        double caloriesConsumed = mealRepository.sumCaloriesByUserAndDate(userId, LocalDate.now());
        int goal = profile != null && profile.getDailyCalorieGoal() != null ? profile.getDailyCalorieGoal() : 2000;
        contextPrefs.put("remainingCalories", Math.max(0, goal - caloriesConsumed));

        String suggestion = openAIService.generateMealPlanSuggestion(contextPrefs);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("suggestion",       suggestion);
        result.put("remainingCalories", contextPrefs.get("remainingCalories"));
        result.put("generatedAt",      LocalDateTime.now().toString());
        return result;
    }

    // ── getDailySuggestions ───────────────────────────────────────────────

    @Override
    public List<Map<String, Object>> getDailySuggestions(Long userId) {
        HealthProfile profile = healthProfileRepository.findByUserId(userId).orElse(null);
        double consumed = mealRepository.sumCaloriesByUserAndDate(userId, LocalDate.now());
        double burned   = activityRepository.sumCaloriesBurnedByUserAndDate(userId, LocalDate.now());
        int goal = profile != null && profile.getDailyCalorieGoal() != null ? profile.getDailyCalorieGoal() : 2000;

        List<Map<String, Object>> suggestions = new ArrayList<>();

        double remaining = goal - consumed;
        if (remaining > 0) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("type",    "calorie_budget");
            s.put("message", String.format("Bạn còn %.0f kcal trong ngân sách hôm nay. Có thể ăn thêm một bữa nhẹ!", remaining));
            s.put("icon",    "🍽️");
            suggestions.add(s);
        } else if (remaining < -200) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("type",    "calorie_overage");
            s.put("message", String.format("Bạn đã vượt quá %.0f kcal so với mục tiêu. Hãy vận động thêm!", Math.abs(remaining)));
            s.put("icon",    "⚠️");
            suggestions.add(s);
        }

        if (profile != null && profile.getBmi() != null) {
            if (profile.getBmi() < 18.5) {
                Map<String, Object> s = new LinkedHashMap<>();
                s.put("type",    "bmi_alert");
                s.put("message", "BMI của bạn cho thấy bạn đang thiếu cân. Hãy tăng khẩu phần ăn và tư vấn chuyên gia.");
                s.put("icon",    "💡");
                suggestions.add(s);
            } else if (profile.getBmi() >= 30.0) {
                Map<String, Object> s = new LinkedHashMap<>();
                s.put("type",    "bmi_alert");
                s.put("message", "BMI của bạn ở mức béo phì. Hãy lập kế hoạch dinh dưỡng với chuyên gia.");
                s.put("icon",    "💡");
                suggestions.add(s);
            }
        }

        return suggestions;
    }

    // ── getConversations ──────────────────────────────────────────────────

    @Override
    public List<Map<String, Object>> getConversations(Long userId) {
        String prefix = userId + ":";
        return conversationStore.entrySet().stream()
                .filter(e -> e.getKey().startsWith(prefix))
                .map(e -> {
                    String convId = e.getKey().substring(prefix.length());
                    List<Map<String, String>> msgs = e.getValue();
                    String lastMsg = msgs.isEmpty() ? "" : msgs.get(msgs.size() - 1).get("content");
                    Map<String, Object> conv = new LinkedHashMap<>();
                    conv.put("conversationId", convId);
                    conv.put("messageCount",   msgs.size());
                    conv.put("lastMessage",    lastMsg.length() > 60 ? lastMsg.substring(0, 60) + "…" : lastMsg);
                    return conv;
                }).toList();
    }

    // ── deleteConversation ────────────────────────────────────────────────

    @Override
    public void deleteConversation(Long userId, String conversationId) {
        conversationStore.remove(userId + ":" + conversationId);
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private String buildSystemPrompt(Long userId) {
        StringBuilder sb = new StringBuilder();
        sb.append("Bạn là trợ lý ảo VitaTrack, chuyên về dinh dưỡng và sức khỏe. ");
        sb.append("Trả lời ngắn gọn, thực tế, bằng tiếng Việt. ");
        sb.append("Không cung cấp chẩn đoán y tế. Khuyên người dùng gặp chuyên gia nếu cần. ");

        healthProfileRepository.findByUserId(userId).ifPresent(p -> {
            sb.append(String.format("Thông tin người dùng: BMI=%.1f (%s), mục tiêu=%s, calo mục tiêu/ngày=%d kcal. ",
                    p.getBmi() != null ? p.getBmi() : 0,
                    p.getBmi() != null ? getBMICategory(p.getBmi()) : "chưa biết",
                    p.getGoalType() != null ? p.getGoalType() : "chưa đặt",
                    p.getDailyCalorieGoal() != null ? p.getDailyCalorieGoal() : 2000));
        });

        return sb.toString();
    }

    private String getBMICategory(double bmi) {
        if (bmi < 18.5) return "thiếu cân";
        if (bmi < 25.0) return "bình thường";
        if (bmi < 30.0) return "thừa cân";
        return "béo phì";
    }
}
