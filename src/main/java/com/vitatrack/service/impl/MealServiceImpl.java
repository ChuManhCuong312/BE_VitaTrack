package com.vitatrack.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vitatrack.dto.ai.FoodImageRequest;
import com.vitatrack.dto.meal.AddMealDTO;
import com.vitatrack.dto.meal.FoodSearchDTO;
import com.vitatrack.dto.meal.MealResponse;
import com.vitatrack.entity.Food;
import com.vitatrack.entity.MealLog;
import com.vitatrack.entity.User;
import com.vitatrack.integration.OpenAIService;
import com.vitatrack.repository.FoodRepository;
import com.vitatrack.repository.HealthProfileRepository;
import com.vitatrack.repository.MealRepository;
import com.vitatrack.repository.UserRepository;
import com.vitatrack.service.MealService;
import com.vitatrack.utils.CalorieUtil;
import com.vitatrack.utils.DateUtil;
import com.vitatrack.utils.PaginationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MealServiceImpl implements MealService {

    private final MealRepository mealRepository;
    private final FoodRepository foodRepository;
    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final OpenAIService openAIService;
    private final CalorieUtil calorieUtil;
    private final DateUtil dateUtil;
    private final PaginationUtil paginationUtil;
    private final ObjectMapper objectMapper;

    // ── getDiary ──────────────────────────────────────────────────────────

    @Override
    public List<MealResponse> getDiary(Long userId, LocalDate date) {
        if (date == null) date = LocalDate.now();
        List<String> userAllergies = getUserAllergies(userId);

        return mealRepository.findByUserIdAndDateOrderByCreatedAtAsc(userId, date)
                .stream()
                .map(log -> toMealResponse(log, userAllergies))
                .collect(Collectors.toList());
    }

    // ── addFoodEntry ──────────────────────────────────────────────────────

    @Override
    public MealResponse addFoodEntry(Long userId, AddMealDTO dto) {
        Food food = foodRepository.findById(dto.getFoodId())
                .orElseThrow(() -> new RuntimeException("Thực phẩm không tìm thấy"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate date = dto.getDate() != null ? dto.getDate() : LocalDate.now();
        double qty = dto.getQuantity();

        MealLog entry = MealLog.builder()
                .user(user)
                .food(food)
                .mealType(dto.getMealType())
                .date(date)
                .quantity(qty)
                .unit(dto.getUnit())
                .calories(calorieUtil.calcNutrient(food.getCaloriesPer100g(), qty))
                .protein(food.getProteinPer100g() != null ? calorieUtil.calcNutrient(food.getProteinPer100g(), qty) : null)
                .carbs(food.getCarbsPer100g() != null ? calorieUtil.calcNutrient(food.getCarbsPer100g(), qty) : null)
                .fat(food.getFatPer100g() != null ? calorieUtil.calcNutrient(food.getFatPer100g(), qty) : null)
                .addedViaAi(dto.isAddedViaAi())
                .build();

        mealRepository.save(entry);
        return toMealResponse(entry, getUserAllergies(userId));
    }

    // ── deleteFoodEntry ───────────────────────────────────────────────────

    @Override
    public void deleteFoodEntry(Long userId, Long entryId) {
        if (!mealRepository.existsByIdAndUserId(entryId, userId)) {
            throw new RuntimeException("Bản ghi không tồn tại hoặc không có quyền xóa.");
        }
        mealRepository.deleteById(entryId);
    }

    // ── searchFood ────────────────────────────────────────────────────────

    @Override
    public Page<FoodSearchDTO> searchFood(String query, int page, int size) {
        return foodRepository.searchByNameOrCategory(query, paginationUtil.of(page, size))
                .map(this::toFoodSearchDTO);
    }

    // ── getFoodDetail ─────────────────────────────────────────────────────

    @Override
    public FoodSearchDTO getFoodDetail(Long foodId) {
        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Thực phẩm không tìm thấy"));
        return toFoodSearchDTO(food);
    }

    // ── recognizeFood (AI vision) ─────────────────────────────────────────

    @Override
    public Map<String, Object> recognizeFood(MultipartFile image) {
        try {
            FoodImageRequest result = openAIService.analyzeFoodImage(
                    image.getBytes(), image.getContentType());

            // Try to match with DB foods
            List<FoodSearchDTO> matches = foodRepository
                    .searchByNameOrCategory(result.getDetectedFoodName(), paginationUtil.of(0, 5))
                    .getContent()
                    .stream().map(this::toFoodSearchDTO).toList();

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("detectedFoodName",   result.getDetectedFoodName());
            response.put("estimatedCalories",  result.getEstimatedCalories());
            response.put("estimatedProtein",   result.getEstimatedProtein());
            response.put("estimatedCarbs",     result.getEstimatedCarbs());
            response.put("estimatedFat",       result.getEstimatedFat());
            response.put("estimatedWeight",    result.getEstimatedWeight());
            response.put("confidence",         result.getConfidence());
            response.put("rawDescription",     result.getRawAiDescription());
            response.put("matchedFoods",       matches);
            return response;
        } catch (Exception e) {
            log.error("Food recognition error: {}", e.getMessage());
            throw new RuntimeException("Không thể phân tích ảnh thực phẩm.");
        }
    }

    // ── getStats ──────────────────────────────────────────────────────────

    @Override
    public Map<String, Object> getStats(Long userId, String period) {
        LocalDate from = dateUtil.periodToStartDate(period);
        LocalDate to   = LocalDate.now();

        List<Object[]> rows = mealRepository.getDailyNutritionStats(userId, from, to);

        List<Map<String, Object>> daily = rows.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("date",     r[0].toString());
            m.put("calories", r[1]);
            m.put("protein",  r[2]);
            m.put("carbs",    r[3]);
            m.put("fat",      r[4]);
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

    private MealResponse toMealResponse(MealLog log, List<String> userAllergies) {
        List<String> matched = new ArrayList<>();
        boolean allergyWarning = false;

        if (!userAllergies.isEmpty() && log.getFood().getAllergens() != null) {
            String allergens = log.getFood().getAllergens().toLowerCase();
            for (String a : userAllergies) {
                if (allergens.contains(a.toLowerCase())) {
                    matched.add(a);
                    allergyWarning = true;
                }
            }
        }

        return MealResponse.builder()
                .id(log.getId())
                .foodId(log.getFood().getId())
                .foodName(log.getFood().getName())
                .mealType(log.getMealType())
                .date(log.getDate())
                .quantity(log.getQuantity())
                .unit(log.getUnit())
                .calories(log.getCalories())
                .protein(log.getProtein())
                .carbs(log.getCarbs())
                .fat(log.getFat())
                .createdAt(log.getCreatedAt())
                .time(log.getCreatedAt() != null
                        ? log.getCreatedAt().format(DateTimeFormatter.ofPattern("HH:mm")) : null)
                .addedViaAi(log.isAddedViaAi())
                .allergyWarning(allergyWarning)
                .matchedAllergens(matched)
                .build();
    }

    private FoodSearchDTO toFoodSearchDTO(Food f) {
        return FoodSearchDTO.builder()
                .id(f.getId())
                .name(f.getName())
                .category(f.getCategory())
                .caloriesPer100g(f.getCaloriesPer100g())
                .proteinPer100g(f.getProteinPer100g())
                .carbsPer100g(f.getCarbsPer100g())
                .fatPer100g(f.getFatPer100g())
                .allergens(f.getAllergens())
                .build();
    }

    private List<String> getUserAllergies(Long userId) {
        return healthProfileRepository.findByUserId(userId)
                .map(hp -> {
                    if (hp.getAllergies() == null) return Collections.<String>emptyList();
                    try {
                        return objectMapper.readValue(hp.getAllergies(), new TypeReference<List<String>>() {});
                    } catch (Exception e) { return Collections.<String>emptyList(); }
                }).orElse(Collections.emptyList());
    }
}
