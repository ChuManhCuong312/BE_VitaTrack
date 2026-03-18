package com.vitatrack.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vitatrack.dto.ai.FoodImageRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class OpenAIService {

    @Value("${openai.api-key}")
    private String apiKey;

    @Value("${openai.model}")
    private String model;

    @Value("${openai.vision-model}")
    private String visionModel;

    @Value("${openai.max-tokens}")
    private int maxTokens;

    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    private WebClient getClient() {
        return webClientBuilder
                .baseUrl("https://api.openai.com/v1")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    // ── Chat completion ────────────────────────────────────────────────────

    /**
     * Send a chat message to GPT and return the assistant reply.
     * @param systemPrompt system-level context (user profile, goals, etc.)
     * @param messages     list of {role, content} maps
     */
    public String chatCompletion(String systemPrompt, List<Map<String, String>> messages) {
        try {
            List<Map<String, String>> allMessages = new java.util.ArrayList<>();
            allMessages.add(Map.of("role", "system", "content", systemPrompt));
            allMessages.addAll(messages);

            Map<String, Object> body = Map.of(
                    "model", model,
                    "messages", allMessages,
                    "max_tokens", maxTokens
            );

            String response = getClient().post()
                    .uri("/chat/completions")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            return root.path("choices").get(0).path("message").path("content").asText();

        } catch (Exception e) {
            log.error("OpenAI chat error: {}", e.getMessage());
            return "Xin lỗi, tôi không thể trả lời lúc này. Vui lòng thử lại sau.";
        }
    }

    // ── Vision / food image analysis ──────────────────────────────────────

    /**
     * Analyze a food image and estimate nutrition info.
     * @param imageBytes raw bytes of the uploaded image
     * @param mimeType   e.g. "image/jpeg"
     */
    public FoodImageRequest analyzeFoodImage(byte[] imageBytes, String mimeType) {
        try {
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            String dataUrl = "data:" + mimeType + ";base64," + base64Image;

            String prompt = """
                Analyze this food image and respond ONLY with a JSON object (no markdown):
                {
                  "detectedFoodName": "...",
                  "estimatedWeight": 150,
                  "estimatedCalories": 320,
                  "estimatedProtein": 12.5,
                  "estimatedCarbs": 45.0,
                  "estimatedFat": 8.0,
                  "confidence": 0.85,
                  "rawAiDescription": "Brief description"
                }
                Weights in grams, calories in kcal, macros in grams per estimated portion.
                """;

            Map<String, Object> body = Map.of(
                    "model", visionModel,
                    "max_tokens", 500,
                    "messages", List.of(Map.of(
                            "role", "user",
                            "content", List.of(
                                    Map.of("type", "text", "text", prompt),
                                    Map.of("type", "image_url",
                                           "image_url", Map.of("url", dataUrl, "detail", "low"))
                            )
                    ))
            );

            String response = getClient().post()
                    .uri("/chat/completions")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            String content = root.path("choices").get(0).path("message").path("content").asText();

            // Strip markdown fences if present
            content = content.replaceAll("```json|```", "").trim();
            return objectMapper.readValue(content, FoodImageRequest.class);

        } catch (Exception e) {
            log.error("OpenAI vision error: {}", e.getMessage());
            return FoodImageRequest.builder()
                    .detectedFoodName("Không xác định")
                    .estimatedCalories(0.0)
                    .confidence(0.0)
                    .rawAiDescription("Không thể phân tích ảnh")
                    .build();
        }
    }

    // ── Meal plan generation ──────────────────────────────────────────────

    public String generateMealPlanSuggestion(Map<String, Object> preferences) {
        String systemPrompt = """
                Bạn là chuyên gia dinh dưỡng của VitaTrack. 
                Tạo gợi ý thực đơn ngắn gọn, phù hợp với người Việt Nam, 
                dựa trên thông tin người dùng cung cấp.
                Trả lời bằng tiếng Việt.
                """;
        String userMessage = "Tạo gợi ý thực đơn với thông tin: " + preferences.toString();
        return chatCompletion(systemPrompt, List.of(Map.of("role", "user", "content", userMessage)));
    }
}
