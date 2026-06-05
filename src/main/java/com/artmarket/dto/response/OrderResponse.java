package com.artmarket.dto.response;

import com.artmarket.entity.OrderStatus;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private Long id;
    private Long clientId;
    private String clientEmail;
    private Long artistProfileId;
    private String artistDisplayName;
    private Long serviceId;
    private String serviceTitle;
    private String serviceName;
    private BigDecimal price;
    private BigDecimal totalPrice;
    private String currency;
    private OrderStatus status;
    private String description;
    private String paymentLink;
    private String resultFileUrl;
    private boolean tosAccepted;
    private List<OrderExtraResponse> selectedExtras;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
