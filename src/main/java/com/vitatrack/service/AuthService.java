package com.vitatrack.service;

import com.vitatrack.dto.auth.AuthResponse;
import com.vitatrack.dto.auth.LoginRequest;
import com.vitatrack.dto.auth.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    void forgotPassword(String email);
    void resetPassword(String token, String newPassword);
    AuthResponse refreshToken(String refreshToken);
    void logout(String refreshToken);
}
