package com.artmarket.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ArtistProfileResponse {
    private Long id;
    private Long userId;
    private String displayName;
    private String bio;
    private String avatarUrl;
    private String bannerUrl;
    private String instagramUrl;
    private String telegramUrl;
    private Double avgRating;
    private Integer totalOrders;
    private boolean isOpenForCommissions;
    private String tosText;
    private int commissionSlotsTotal;
    private int commissionSlotsUsed;
    private int slotsAvailable;
    private List<PortfolioItemResponse> portfolioItems;
    private List<ArtistServiceResponse> services;
}
