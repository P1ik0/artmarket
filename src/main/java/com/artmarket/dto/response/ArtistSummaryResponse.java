package com.artmarket.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class ArtistSummaryResponse {
    private Long id;
    private String displayName;
    private String avatarUrl;
    private String bannerUrl;
    private Double avgRating;
    private Integer totalOrders;
    private BigDecimal minPrice;
    private boolean isOpenForCommissions;
    private int commissionSlotsTotal;
    private int commissionSlotsUsed;
}
