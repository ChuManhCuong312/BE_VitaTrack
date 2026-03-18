package com.vitatrack.controller;

import com.vitatrack.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ── Users ─────────────────────────────────────────────────────────────

    /** GET /admin/users?search=&role=&page=0&size=10 */
    @GetMapping("/users")
    public ResponseEntity<Page<Map<String, Object>>> getAllUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getAllUsers(search, role, page, size));
    }

    /** GET /admin/users/:id */
    @GetMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getUserById(id));
    }

    /** PATCH /admin/users/:id/role  { role } */
    @PatchMapping("/users/{id}/role")
    public ResponseEntity<Map<String, Object>> updateUserRole(@PathVariable Long id,
                                                               @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(adminService.updateUserRole(id, body.get("role")));
    }

    /** PATCH /admin/users/:id/toggle-status */
    @PatchMapping("/users/{id}/toggle-status")
    public ResponseEntity<Map<String, Object>> toggleUserStatus(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleUserStatus(id));
    }

    /** DELETE /admin/users/:id */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa người dùng."));
    }

    // ── Foods ─────────────────────────────────────────────────────────────

    /** GET /admin/foods?search=&category=&page=0&size=10 */
    @GetMapping("/foods")
    public ResponseEntity<Page<Map<String, Object>>> getAllFoods(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getAllFoods(search, category, page, size));
    }

    /** POST /admin/foods */
    @PostMapping("/foods")
    public ResponseEntity<Map<String, Object>> createFood(@RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(adminService.createFood(data));
    }

    /** PUT /admin/foods/:id */
    @PutMapping("/foods/{id}")
    public ResponseEntity<Map<String, Object>> updateFood(@PathVariable Long id,
                                                           @RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(adminService.updateFood(id, data));
    }

    /** DELETE /admin/foods/:id */
    @DeleteMapping("/foods/{id}")
    public ResponseEntity<Map<String, String>> deleteFood(@PathVariable Long id) {
        adminService.deleteFood(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa thực phẩm."));
    }

    /** POST /admin/foods/import  (multipart CSV/Excel) */
    @PostMapping("/foods/import")
    public ResponseEntity<Map<String, Object>> importFoods(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(adminService.importFoodsFromFile(file));
    }

    // ── Dashboard & Logs ──────────────────────────────────────────────────

    /** GET /admin/dashboard */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    /** GET /admin/logs?page=0&size=20 */
    @GetMapping("/logs")
    public ResponseEntity<List<Map<String, Object>>> getSystemLogs(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.getSystemLogs(page, size));
    }

    // ── Expert verification ───────────────────────────────────────────────

    /** GET /admin/experts/pending */
    @GetMapping("/experts/pending")
    public ResponseEntity<List<Map<String, Object>>> getPendingExperts() {
        return ResponseEntity.ok(adminService.getPendingExperts());
    }

    /** PATCH /admin/experts/:id/verify */
    @PatchMapping("/experts/{id}/verify")
    public ResponseEntity<Map<String, Object>> verifyExpert(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.verifyExpert(id));
    }

    /** PATCH /admin/experts/:id/reject  { reason } */
    @PatchMapping("/experts/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectExpert(@PathVariable Long id,
                                                             @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(adminService.rejectExpert(id, body.get("reason")));
    }
}
