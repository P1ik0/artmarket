package com.artmarket.mapper;

import com.artmarket.dto.response.PortfolioItemResponse;
import com.artmarket.entity.PortfolioItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PortfolioItemMapper {

    public PortfolioItemResponse toResponse(PortfolioItem item) {
        return PortfolioItemResponse.builder()
                .id(item.getId())
                .title(item.getTitle())
                .description(item.getDescription())
                .imageUrl(item.getImageUrl())
                .category(item.getCategory())
                .createdAt(item.getCreatedAt())
                .build();
    }

    public List<PortfolioItemResponse> toResponseList(List<PortfolioItem> items) {
        return items.stream().map(this::toResponse).toList();
    }
}
