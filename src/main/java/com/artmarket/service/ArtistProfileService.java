package com.artmarket.service;

import com.artmarket.dto.request.ArtistProfileRequest;
import com.artmarket.dto.response.ArtistProfileResponse;
import com.artmarket.dto.response.ArtistSummaryResponse;
import com.artmarket.dto.response.PagedResponse;

import java.math.BigDecimal;

public interface ArtistProfileService {
    PagedResponse<ArtistSummaryResponse> findAll(String search, String category, Double minRating,
                                                  BigDecimal maxPrice, BigDecimal minPrice,
                                                  Boolean openOnly, String sortBy, int page, int size);
    ArtistProfileResponse findById(Long id);
    ArtistProfileResponse updateProfile(String email, ArtistProfileRequest request);
    ArtistProfileResponse toggleCommissionStatus(String email);
    ArtistProfileResponse updateSlots(String email, int slotsTotal);
    ArtistProfileResponse updateTos(String email, String tosText);
    void recalculateRating(Long artistProfileId);
}
