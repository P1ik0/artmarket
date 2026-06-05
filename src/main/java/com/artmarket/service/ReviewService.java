package com.artmarket.service;

import com.artmarket.dto.request.ReviewRequest;
import com.artmarket.dto.response.ReviewResponse;

import java.util.List;

public interface ReviewService {
    List<ReviewResponse> findByArtist(Long artistProfileId);
    ReviewResponse createReview(String clientEmail, Long orderId, ReviewRequest request);
}
