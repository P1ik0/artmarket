package com.artmarket.mapper;

import com.artmarket.dto.response.ArtistServiceResponse;
import com.artmarket.dto.response.ServiceExtraResponse;
import com.artmarket.entity.ArtistService;
import com.artmarket.entity.ServiceExtra;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ArtistServiceMapper {

    public ArtistServiceResponse toResponse(ArtistService service) {
        List<ServiceExtraResponse> extras = service.getExtras() == null ? List.of() :
                service.getExtras().stream().map(this::extraToResponse).toList();
        return ArtistServiceResponse.builder()
                .id(service.getId())
                .title(service.getTitle())
                .description(service.getDescription())
                .price(service.getPrice())
                .currency(service.getCurrency())
                .deliveryDays(service.getDeliveryDays())
                .deadlineFlexible(service.isDeadlineFlexible())
                .isActive(service.isActive())
                .extras(extras)
                .build();
    }

    public List<ArtistServiceResponse> toResponseList(List<ArtistService> services) {
        return services.stream().map(this::toResponse).toList();
    }

    private ServiceExtraResponse extraToResponse(ServiceExtra e) {
        return ServiceExtraResponse.builder()
                .id(e.getId())
                .serviceId(e.getService().getId())
                .title(e.getTitle())
                .description(e.getDescription())
                .price(e.getPrice())
                .sortOrder(e.getSortOrder())
                .isActive(e.isActive())
                .build();
    }
}
