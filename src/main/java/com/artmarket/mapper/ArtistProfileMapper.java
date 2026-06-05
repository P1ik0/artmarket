package com.artmarket.mapper;

import com.artmarket.dto.response.ArtistProfileResponse;
import com.artmarket.dto.response.ArtistSummaryResponse;
import com.artmarket.entity.ArtistProfile;
import com.artmarket.entity.ArtistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ArtistProfileMapper {

    private final PortfolioItemMapper portfolioItemMapper;
    private final ArtistServiceMapper artistServiceMapper;

    public ArtistProfileResponse toResponse(ArtistProfile profile) {
        return ArtistProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .displayName(profile.getDisplayName())
                .bio(profile.getBio())
                .avatarUrl(profile.getAvatarUrl())
                .bannerUrl(profile.getBannerUrl())
                .instagramUrl(profile.getInstagramUrl())
                .telegramUrl(profile.getTelegramUrl())
                .avgRating(profile.getAvgRating())
                .totalOrders(profile.getTotalOrders())
                .isOpenForCommissions(profile.isOpenForCommissions())
                .tosText(profile.getTosText())
                .commissionSlotsTotal(profile.getCommissionSlotsTotal())
                .commissionSlotsUsed(profile.getCommissionSlotsUsed())
                .slotsAvailable(Math.max(0, profile.getCommissionSlotsTotal() - profile.getCommissionSlotsUsed()))
                .portfolioItems(portfolioItemMapper.toResponseList(profile.getPortfolioItems()))
                .services(artistServiceMapper.toResponseList(profile.getServices()))
                .build();
    }

    public ArtistSummaryResponse toSummary(ArtistProfile profile) {
        BigDecimal minPrice = profile.getServices().stream()
                .filter(ArtistService::isActive)
                .map(ArtistService::getPrice)
                .min(BigDecimal::compareTo)
                .orElse(null);

        return ArtistSummaryResponse.builder()
                .id(profile.getId())
                .displayName(profile.getDisplayName())
                .avatarUrl(profile.getAvatarUrl())
                .bannerUrl(profile.getBannerUrl())
                .avgRating(profile.getAvgRating())
                .totalOrders(profile.getTotalOrders())
                .minPrice(minPrice)
                .isOpenForCommissions(profile.isOpenForCommissions())
                .commissionSlotsTotal(profile.getCommissionSlotsTotal())
                .commissionSlotsUsed(profile.getCommissionSlotsUsed())
                .build();
    }

    public List<ArtistSummaryResponse> toSummaryList(List<ArtistProfile> profiles) {
        return profiles.stream().map(this::toSummary).toList();
    }
}
