package com.vitatrack.service;

import com.vitatrack.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface UserService {
    User getProfile(Long userId);
    User updateProfile(Long userId, Map<String, Object> updates);
    void changePassword(Long userId, String oldPassword, String newPassword);
    String uploadAvatar(Long userId, MultipartFile file);
}
