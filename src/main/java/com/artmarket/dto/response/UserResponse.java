package com.artmarket.dto.response;

import com.artmarket.entity.Role;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String email;
    private Role role;
    private LocalDateTime createdAt;
    private boolean isActive;
    private Long artistProfileId;
}
