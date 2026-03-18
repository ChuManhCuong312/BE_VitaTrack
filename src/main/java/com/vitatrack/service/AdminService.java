package com.vitatrack.service;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface AdminService {
    Page<Map<String, Object>> getAllUsers(String search, String role, int page, int size);
    Map<String, Object> getUserById(Long id);
    Map<String, Object> updateUserRole(Long id, String role);
    Map<String, Object> toggleUserStatus(Long id);
    void deleteUser(Long id);

    Page<Map<String, Object>> getAllFoods(String search, String category, int page, int size);
    Map<String, Object> createFood(Map<String, Object> data);
    Map<String, Object> updateFood(Long id, Map<String, Object> data);
    void deleteFood(Long id);
    Map<String, Object> importFoodsFromFile(MultipartFile file);

    Map<String, Object> getDashboardStats();
    List<Map<String, Object>> getSystemLogs(int page, int size);

    List<Map<String, Object>> getPendingExperts();
    Map<String, Object> verifyExpert(Long id);
    Map<String, Object> rejectExpert(Long id, String reason);
}
