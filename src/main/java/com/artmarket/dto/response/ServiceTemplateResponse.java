package com.artmarket.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class ServiceTemplateResponse {
    private Long id;
    private String category;
    private String title;
    private String description;
    private BigDecimal suggestedPriceMin;
    private BigDecimal suggestedPriceMax;
    private Integer suggestedDays;
    private String tags;
}
