package com.vitatrack.controller;

import com.vitatrack.dto.ai.AIChatRequest;
import com.vitatrack.entity.User;
import com.vitatrack.service.AIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    /** POST /ai/chat  { message, conversationId? } */
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> sendMessage(
            @AuthenticationPrincipal User user,
            @RequestBody AIChatRequest request) {
        return ResponseEntity.ok(aiService.sendMessage(user.getId(), request.getMessage(), request.getConversationId()));
    }

    /** GET /ai/chat/history?conversationId=xxx */
    @GetMapping("/chat/history")
    public ResponseEntity<List<Map<String, Object>>> getChatHistory(
            @AuthenticationPrincipal User user,
            @RequestParam String conversationId) {
        return ResponseEntity.ok(aiService.getChatHistory(user.getId(), conversationId));
    }

    /** POST /ai/meal-plan */
    @PostMapping("/meal-plan")
    public ResponseEntity<Map<String, Object>> generateMealPlan(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, Object> preferences) {
        return ResponseEntity.ok(aiService.generateMealPlan(user.getId(), preferences));
    }

    /** POST /ai/food-analyze  (multipart image) */
    @PostMapping("/food-analyze")
    public ResponseEntity<Map<String, Object>> analyzeFoodImage(
            @AuthenticationPrincipal User user,
            @RequestParam("image") MultipartFile image) {
        // Delegate to meal service for recognition
        // Could also wire MealService here – re-use the recognizeFood pipeline
        return ResponseEntity.ok(Map.of("message", "Use /foods/recognize endpoint for food image analysis."));
    }

    /** GET /ai/suggestions */
    @GetMapping("/suggestions")
    public ResponseEntity<List<Map<String, Object>>> getDailySuggestions(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(aiService.getDailySuggestions(user.getId()));
    }

    /** GET /ai/conversations */
    @GetMapping("/conversations")
    public ResponseEntity<List<Map<String, Object>>> getConversations(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(aiService.getConversations(user.getId()));
    }

    /** DELETE /ai/conversations/:id */
    @DeleteMapping("/conversations/{id}")
    public ResponseEntity<Map<String, String>> deleteConversation(
            @AuthenticationPrincipal User user,
            @PathVariable String id) {
        aiService.deleteConversation(user.getId(), id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa hội thoại."));
    }
}
