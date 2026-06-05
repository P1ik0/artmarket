package com.artmarket.service;

import com.artmarket.dto.request.LoginRequest;
import com.artmarket.dto.request.RegisterRequest;
import com.artmarket.dto.response.AuthResponse;
import com.artmarket.dto.response.UserResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserResponse getCurrentUser(String email);
}
