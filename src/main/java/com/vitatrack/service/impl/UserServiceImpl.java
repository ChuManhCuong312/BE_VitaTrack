package com.vitatrack.service.impl;

import com.vitatrack.entity.User;
import com.vitatrack.integration.CloudinaryService;
import com.vitatrack.repository.UserRepository;
import com.vitatrack.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryService cloudinaryService;

    @Override
    public User getProfile(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public User updateProfile(Long userId, Map<String, Object> updates) {
        User user = getProfile(userId);
        if (updates.containsKey("fullName")) user.setFullName((String) updates.get("fullName"));
        return userRepository.save(user);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getProfile(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new BadCredentialsException("Mật khẩu cũ không đúng.");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        String url = cloudinaryService.uploadImage(file, "avatars");
        User user = getProfile(userId);
        user.setAvatarUrl(url);
        userRepository.save(user);
        return url;
    }
}
