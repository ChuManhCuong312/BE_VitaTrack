package com.vitatrack.controller;

import com.vitatrack.dto.health.HealthProfileDTO;
import com.vitatrack.entity.User;
import com.vitatrack.service.HealthProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/health")
@RequiredArgsConstructor
public class HealthProfileController {

    private final HealthProfileService healthProfileService;

    /** GET /health/metrics */
    @GetMapping("/metrics")
    public ResponseEntity<HealthProfileDTO> getMetrics(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(healthProfileService.getMetrics(user.getId()));
    }

    /** POST /health/metrics */
    @PostMapping("/metrics")
    public ResponseEntity<HealthProfileDTO> saveMetrics(@AuthenticationPrincipal User user,
                                                         @RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(healthProfileService.saveMetrics(user.getId(), data));
    }

    /** GET /health/metrics/history?period=7d */
    @GetMapping("/metrics/history")
    public ResponseEntity<HealthProfileDTO> getMetricsHistory(@AuthenticationPrincipal User user,
                                                                @RequestParam(defaultValue = "7d") String period) {
        return ResponseEntity.ok(healthProfileService.getMetricsHistory(user.getId(), period));
    }

    /** GET /health/goals */
    @GetMapping("/goals")
    public ResponseEntity<HealthProfileDTO> getGoals(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(healthProfileService.getGoals(user.getId()));
    }

    /** PUT /health/goals */
    @PutMapping("/goals")
    public ResponseEntity<HealthProfileDTO> updateGoals(@AuthenticationPrincipal User user,
                                                         @RequestBody Map<String, Object> goals) {
        return ResponseEntity.ok(healthProfileService.updateGoals(user.getId(), goals));
    }
}
