package com.artmarket.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class OrderExtraResponse {
    private Long id;
    private Long extraId;
    private String title;
    private BigDecimal priceAtOrder;
}
