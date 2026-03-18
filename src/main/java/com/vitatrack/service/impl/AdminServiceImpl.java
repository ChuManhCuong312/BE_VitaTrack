package com.vitatrack.service.impl;

import com.vitatrack.entity.Food;
import com.vitatrack.entity.Role;
import com.vitatrack.entity.User;
import com.vitatrack.repository.FoodRepository;
import com.vitatrack.repository.UserRepository;
import com.vitatrack.service.AdminService;
import com.vitatrack.utils.PaginationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final FoodRepository foodRepository;
    private final PaginationUtil paginationUtil;

    // ── Users ─────────────────────────────────────────────────────────────

    @Override
    public Page<Map<String, Object>> getAllUsers(String search, String role, int page, int size) {
        Role roleEnum = null;
        if (role != null && !role.isBlank()) {
            try { roleEnum = Role.valueOf(role.toUpperCase()); } catch (Exception ignored) {}
        }
        return userRepository.findAllWithFilters(
                search == null || search.isBlank() ? null : search,
                roleEnum,
                paginationUtil.of(page, size, "createdAt", "desc")
        ).map(this::userToMap);
    }

    @Override
    public Map<String, Object> getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::userToMap)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }

    @Override
    public Map<String, Object> updateUserRole(Long id, String role) {
        User user = userRepository.findById(id).orElseThrow();
        user.setRole(Role.valueOf(role.toUpperCase()));
        return userToMap(userRepository.save(user));
    }

    @Override
    public Map<String, Object> toggleUserStatus(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setActive(!user.isActive());
        return userToMap(userRepository.save(user));
    }

    @Override
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) throw new RuntimeException("User not found");
        userRepository.deleteById(id);
    }

    // ── Foods ─────────────────────────────────────────────────────────────

    @Override
    public Page<Map<String, Object>> getAllFoods(String search, String category, int page, int size) {
        return foodRepository.findAllWithFilters(
                search == null || search.isBlank() ? null : search,
                category == null || category.isBlank() ? null : category,
                paginationUtil.of(page, size, "name", "asc")
        ).map(this::foodToMap);
    }

    @Override
    public Map<String, Object> createFood(Map<String, Object> data) {
        Food food = buildFoodFromMap(data);
        food.setCreatedByAdmin(true);
        return foodToMap(foodRepository.save(food));
    }

    @Override
    public Map<String, Object> updateFood(Long id, Map<String, Object> data) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Thực phẩm không tồn tại."));
        applyFoodUpdates(food, data);
        return foodToMap(foodRepository.save(food));
    }

    @Override
    public void deleteFood(Long id) {
        if (!foodRepository.existsById(id)) throw new RuntimeException("Thực phẩm không tồn tại.");
        foodRepository.deleteById(id);
    }

    @Override
    public Map<String, Object> importFoodsFromFile(MultipartFile file) {
        int created = 0, skipped = 0;
        try {
            CSVParser parser = CSVFormat.DEFAULT.withFirstRecordAsHeader()
                    .parse(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));

            for (CSVRecord record : parser) {
                try {
                    Food food = Food.builder()
                            .name(record.get("name"))
                            .caloriesPer100g(Double.parseDouble(record.get("calories_per100g")))
                            .proteinPer100g(parseOptionalDouble(record, "protein_per100g"))
                            .carbsPer100g(parseOptionalDouble(record, "carbs_per100g"))
                            .fatPer100g(parseOptionalDouble(record, "fat_per100g"))
                            .category(record.isMapped("category") ? record.get("category") : null)
                            .allergens(record.isMapped("allergens") ? record.get("allergens") : null)
                            .createdByAdmin(true)
                            .build();
                    foodRepository.save(food);
                    created++;
                } catch (Exception e) {
                    log.warn("Skipped CSV row: {}", e.getMessage());
                    skipped++;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Lỗi đọc file: " + e.getMessage());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("created", created);
        result.put("skipped", skipped);
        return result;
    }

    // ── Dashboard Stats ───────────────────────────────────────────────────

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers",    userRepository.countByRole(Role.USER));
        stats.put("totalExperts",  userRepository.countByRole(Role.EXPERT));
        stats.put("totalFoods",    foodRepository.count());
        stats.put("activeUsers",   userRepository.countByIsActive(true));
        stats.put("pendingExperts", userRepository.findByRoleAndExpertStatus(Role.EXPERT, "pending").size());
        return stats;
    }

    @Override
    public List<Map<String, Object>> getSystemLogs(int page, int size) {
        // Stub – in production integrate with a logging framework or audit table
        return List.of(Map.of("message", "Log endpoint stub – integrate with audit table.", "level", "INFO"));
    }

    // ── Expert verification ────────────────────────────────────────────────

    @Override
    public List<Map<String, Object>> getPendingExperts() {
        return userRepository.findByRoleAndExpertStatus(Role.EXPERT, "pending")
                .stream().map(this::userToMap).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> verifyExpert(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setRole(Role.EXPERT);
        user.setExpertStatus("verified");
        return userToMap(userRepository.save(user));
    }

    @Override
    public Map<String, Object> rejectExpert(Long id, String reason) {
        User user = userRepository.findById(id).orElseThrow();
        user.setExpertStatus("rejected");
        user.setExpertRejectReason(reason);
        return userToMap(userRepository.save(user));
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private Map<String, Object> userToMap(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",           u.getId());
        m.put("email",        u.getEmail());
        m.put("fullName",     u.getFullName());
        m.put("role",         u.getRole().name().toLowerCase());
        m.put("isActive",     u.isActive());
        m.put("avatarUrl",    u.getAvatarUrl());
        m.put("expertStatus", u.getExpertStatus());
        m.put("createdAt",    u.getCreatedAt() != null ? u.getCreatedAt().toString() : null);
        return m;
    }

    private Map<String, Object> foodToMap(Food f) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",              f.getId());
        m.put("name",            f.getName());
        m.put("caloriesPer100g", f.getCaloriesPer100g());
        m.put("proteinPer100g",  f.getProteinPer100g());
        m.put("carbsPer100g",    f.getCarbsPer100g());
        m.put("fatPer100g",      f.getFatPer100g());
        m.put("category",        f.getCategory());
        m.put("allergens",       f.getAllergens());
        return m;
    }

    private Food buildFoodFromMap(Map<String, Object> data) {
        return Food.builder()
                .name((String) data.get("name"))
                .caloriesPer100g(toDouble(data.get("caloriesPer100g")))
                .proteinPer100g(toDoubleOpt(data.get("proteinPer100g")))
                .carbsPer100g(toDoubleOpt(data.get("carbsPer100g")))
                .fatPer100g(toDoubleOpt(data.get("fatPer100g")))
                .category((String) data.get("category"))
                .allergens((String) data.get("allergens"))
                .build();
    }

    private void applyFoodUpdates(Food food, Map<String, Object> data) {
        if (data.containsKey("name"))            food.setName((String) data.get("name"));
        if (data.containsKey("caloriesPer100g")) food.setCaloriesPer100g(toDouble(data.get("caloriesPer100g")));
        if (data.containsKey("proteinPer100g"))  food.setProteinPer100g(toDoubleOpt(data.get("proteinPer100g")));
        if (data.containsKey("carbsPer100g"))    food.setCarbsPer100g(toDoubleOpt(data.get("carbsPer100g")));
        if (data.containsKey("fatPer100g"))      food.setFatPer100g(toDoubleOpt(data.get("fatPer100g")));
        if (data.containsKey("category"))        food.setCategory((String) data.get("category"));
        if (data.containsKey("allergens"))       food.setAllergens((String) data.get("allergens"));
    }

    private double toDouble(Object val) {
        if (val == null) return 0.0;
        if (val instanceof Number n) return n.doubleValue();
        return Double.parseDouble(val.toString());
    }

    private Double toDoubleOpt(Object val) {
        if (val == null) return null;
        return toDouble(val);
    }

    private Double parseOptionalDouble(CSVRecord record, String column) {
        try {
            if (record.isMapped(column)) return Double.parseDouble(record.get(column));
        } catch (Exception ignored) {}
        return null;
    }
}
