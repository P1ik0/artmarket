package com.artmarket.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ArtistServiceResponse {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String currency;
    private Integer deliveryDays;
    private boolean deadlineFlexible;
    private boolean isActive;
    private List<ServiceExtraResponse> extras;
}
