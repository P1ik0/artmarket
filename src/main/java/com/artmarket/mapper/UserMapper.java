package com.artmarket.mapper;

import com.artmarket.dto.response.UserResponse;
import com.artmarket.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        Long artistProfileId = (user.getArtistProfile() != null)
                ? user.getArtistProfile().getId() : null;

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .isActive(user.isActive())
                .artistProfileId(artistProfileId)
                .build();
    }
}
