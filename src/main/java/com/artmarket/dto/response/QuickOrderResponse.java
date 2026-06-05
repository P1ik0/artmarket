package com.artmarket.dto.response;

import com.artmarket.entity.QuickOrderStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class QuickOrderResponse {
    private Long id;
    private Long artistId;
    private String artistDisplayName;
    private Long serviceId;
    private String serviceTitle;
    private String clientEmail;
    private String clientName;
    private String description;
    private BigDecimal budget;
    private QuickOrderStatus status;
    private LocalDateTime createdAt;
}
