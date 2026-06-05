package com.artmarket.service;

import com.artmarket.dto.request.QuickOrderRequestDto;
import com.artmarket.dto.response.QuickOrderResponse;
import com.artmarket.entity.QuickOrderStatus;

import java.util.List;

public interface QuickOrderService {
    QuickOrderResponse create(QuickOrderRequestDto dto);
    List<QuickOrderResponse> getMyRequests(String artistEmail);
    QuickOrderResponse updateStatus(Long id, QuickOrderStatus status, String artistEmail);
}
