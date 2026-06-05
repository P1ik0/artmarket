package com.artmarket.service.impl;

import com.artmarket.dto.response.ServiceTemplateResponse;
import com.artmarket.entity.ServiceTemplate;
import com.artmarket.repository.ServiceTemplateRepository;
import com.artmarket.service.ServiceTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceTemplateServiceImpl implements ServiceTemplateService {

    private final ServiceTemplateRepository serviceTemplateRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ServiceTemplateResponse> findAll() {
        return serviceTemplateRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, List<ServiceTemplateResponse>> findGroupedByCategory() {
        return serviceTemplateRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.groupingBy(
                        ServiceTemplateResponse::getCategory,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceTemplateResponse> findByCategory(String category) {
        return serviceTemplateRepository.findByCategoryOrderByTitle(category)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ServiceTemplateResponse toResponse(ServiceTemplate t) {
        return ServiceTemplateResponse.builder()
                .id(t.getId())
                .category(t.getCategory())
                .title(t.getTitle())
                .description(t.getDescription())
                .suggestedPriceMin(t.getSuggestedPriceMin())
                .suggestedPriceMax(t.getSuggestedPriceMax())
                .suggestedDays(t.getSuggestedDays())
                .tags(t.getTags())
                .build();
    }
}
