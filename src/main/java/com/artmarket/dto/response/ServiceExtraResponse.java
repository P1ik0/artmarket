package com.artmarket.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class ServiceExtraResponse {
    private Long id;
    private Long serviceId;
    private String title;
    private String description;
    private BigDecimal price;
    private int sortOrder;
    private boolean isActive;
}
