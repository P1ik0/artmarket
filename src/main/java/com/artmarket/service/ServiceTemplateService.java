package com.artmarket.service;

import com.artmarket.dto.response.ServiceTemplateResponse;

import java.util.List;
import java.util.Map;

public interface ServiceTemplateService {
    List<ServiceTemplateResponse> findAll();
    Map<String, List<ServiceTemplateResponse>> findGroupedByCategory();
    List<ServiceTemplateResponse> findByCategory(String category);
}
