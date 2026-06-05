package com.artmarket.service.impl;

import com.artmarket.dto.request.LoginRequest;
import com.artmarket.dto.request.RegisterRequest;
import com.artmarket.dto.response.AuthResponse;
import com.artmarket.dto.response.UserResponse;
import com.artmarket.entity.ArtistProfile;
import com.artmarket.entity.Role;
import com.artmarket.entity.User;
import com.artmarket.exception.BusinessException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.mapper.UserMapper;
import com.artmarket.repository.ArtistProfileRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.security.JwtUtils;
import com.artmarket.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .isActive(true)
                .build();
        userRepository.save(user);

        Long artistProfileId = null;
        if (user.getRole() == Role.ARTIST) {
            String name = (request.getDisplayName() != null && !request.getDisplayName().isBlank())
                    ? request.getDisplayName() : request.getEmail().split("@")[0];
            ArtistProfile profile = ArtistProfile.builder()
                    .user(user)
                    .displayName(name)
                    .avgRating(0.0)
                    .totalOrders(0)
                    .build();
            artistProfileRepository.save(profile);
            artistProfileId = profile.getId();
        }

        String token = jwtUtils.generateToken(user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole())
                .userId(user.getId())
                .artistProfileId(artistProfileId)
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.isActive()) {
            throw new BusinessException("Account is blocked");
        }

        Long artistProfileId = artistProfileRepository.findByUserId(user.getId())
                .map(ArtistProfile::getId)
                .orElse(null);

        String token = jwtUtils.generateToken(user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole())
                .userId(user.getId())
                .artistProfileId(artistProfileId)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return userMapper.toResponse(user);
    }
}
