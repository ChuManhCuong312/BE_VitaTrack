package com.vitatrack.service;

import java.util.List;
import java.util.Map;

public interface AIService {
    Map<String, Object> sendMessage(Long userId, String message, String conversationId);
    List<Map<String, Object>> getChatHistory(Long userId, String conversationId);
    Map<String, Object> generateMealPlan(Long userId, Map<String, Object> preferences);
    List<Map<String, Object>> getDailySuggestions(Long userId);
    List<Map<String, Object>> getConversations(Long userId);
    void deleteConversation(Long userId, String conversationId);
}
