package com.artmarket.service;

import com.artmarket.dto.request.PortfolioItemRequest;
import com.artmarket.dto.response.PortfolioItemResponse;

import java.util.List;

public interface PortfolioService {
    List<PortfolioItemResponse> findByArtist(Long artistProfileId);
    PortfolioItemResponse addItem(String email, PortfolioItemRequest request);
    void deleteItem(String email, Long itemId);
}
