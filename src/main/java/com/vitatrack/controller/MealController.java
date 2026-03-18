package com.vitatrack.controller;

import com.vitatrack.dto.meal.AddMealDTO;
import com.vitatrack.dto.meal.FoodSearchDTO;
import com.vitatrack.dto.meal.MealResponse;
import com.vitatrack.entity.User;
import com.vitatrack.service.MealService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class MealController {

    private final MealService mealService;

    // ── Diary ─────────────────────────────────────────────────────────────

    /** GET /meals/diary?date=2024-06-01 */
    @GetMapping("/meals/diary")
    public ResponseEntity<List<MealResponse>> getDiary(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(mealService.getDiary(user.getId(), date));
    }

    /** POST /meals/diary */
    @PostMapping("/meals/diary")
    public ResponseEntity<MealResponse> addFoodEntry(@AuthenticationPrincipal User user,
                                                      @Valid @RequestBody AddMealDTO dto) {
        return ResponseEntity.ok(mealService.addFoodEntry(user.getId(), dto));
    }

    /** DELETE /meals/diary/:id */
    @DeleteMapping("/meals/diary/{id}")
    public ResponseEntity<Map<String, String>> deleteFoodEntry(@AuthenticationPrincipal User user,
                                                                @PathVariable Long id) {
        mealService.deleteFoodEntry(user.getId(), id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa."));
    }

    /** GET /meals/stats?period=7d */
    @GetMapping("/meals/stats")
    public ResponseEntity<Map<String, Object>> getStats(@AuthenticationPrincipal User user,
                                                         @RequestParam(defaultValue = "7d") String period) {
        return ResponseEntity.ok(mealService.getStats(user.getId(), period));
    }

    // ── Foods ─────────────────────────────────────────────────────────────

    /** GET /foods/search?q=cơm&page=0&size=20 */
    @GetMapping("/foods/search")
    public ResponseEntity<Page<FoodSearchDTO>> searchFood(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(mealService.searchFood(q, page, size));
    }

    /** GET /foods/:id */
    @GetMapping("/foods/{id}")
    public ResponseEntity<FoodSearchDTO> getFoodDetail(@PathVariable Long id) {
        return ResponseEntity.ok(mealService.getFoodDetail(id));
    }

    /** POST /foods/recognize  (multipart image) */
    @PostMapping("/foods/recognize")
    public ResponseEntity<Map<String, Object>> recognizeFood(
            @RequestParam("image") MultipartFile image) {
        return ResponseEntity.ok(mealService.recognizeFood(image));
    }
}
