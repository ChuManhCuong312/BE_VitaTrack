package com.vitatrack.service;

import com.vitatrack.dto.health.HealthProfileDTO;

import java.util.Map;

public interface HealthProfileService {
    HealthProfileDTO getMetrics(Long userId);
    HealthProfileDTO saveMetrics(Long userId, Map<String, Object> data);
    HealthProfileDTO getMetricsHistory(Long userId, String period);
    HealthProfileDTO getGoals(Long userId);
    HealthProfileDTO updateGoals(Long userId, Map<String, Object> goals);
}
