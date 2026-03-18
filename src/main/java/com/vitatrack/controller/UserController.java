package com.vitatrack.controller;

import com.vitatrack.entity.User;
import com.vitatrack.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** GET /users/me */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getProfile(@AuthenticationPrincipal User user) {
        User profile = userService.getProfile(user.getId());
        return ResponseEntity.ok(Map.of(
                "id",        profile.getId(),
                "email",     profile.getEmail(),
                "fullName",  profile.getFullName(),
                "role",      profile.getRole().name().toLowerCase(),
                "avatarUrl", profile.getAvatarUrl() != null ? profile.getAvatarUrl() : "",
                "isActive",  profile.isActive()
        ));
    }

    /** PUT /users/me */
    @PutMapping("/me")
    public ResponseEntity<User> updateProfile(@AuthenticationPrincipal User user,
                                              @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(userService.updateProfile(user.getId(), updates));
    }

    /** POST /users/me/password  { oldPassword, newPassword } */
    @PostMapping("/me/password")
    public ResponseEntity<Map<String, String>> changePassword(@AuthenticationPrincipal User user,
                                                               @RequestBody Map<String, String> body) {
        userService.changePassword(user.getId(), body.get("oldPassword"), body.get("newPassword"));
        return ResponseEntity.ok(Map.of("message", "Mật khẩu đã được cập nhật."));
    }

    /** POST /users/me/avatar  (multipart) */
    @PostMapping("/me/avatar")
    public ResponseEntity<Map<String, String>> uploadAvatar(@AuthenticationPrincipal User user,
                                                             @RequestParam("avatar") MultipartFile file) {
        String url = userService.uploadAvatar(user.getId(), file);
        return ResponseEntity.ok(Map.of("avatarUrl", url));
    }
}
