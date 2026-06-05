package com.artmarket.service.impl;

import com.artmarket.dto.request.ServiceExtraRequest;
import com.artmarket.dto.response.ServiceExtraResponse;
import com.artmarket.entity.ArtistProfile;
import com.artmarket.entity.ArtistService;
import com.artmarket.entity.ServiceExtra;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.BusinessException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.repository.ArtistProfileRepository;
import com.artmarket.repository.ArtistServiceRepository;
import com.artmarket.repository.ServiceExtraRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.service.ServiceExtraService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceExtraServiceImpl implements ServiceExtraService {

    private final ServiceExtraRepository repo;
    private final ArtistServiceRepository artistServiceRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ServiceExtraResponse> getExtras(Long serviceId) {
        return repo.findByServiceIdOrderBySortOrderAsc(serviceId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceExtraResponse> getActiveExtras(Long serviceId) {
        return repo.findByServiceIdOrderBySortOrderAsc(serviceId)
                .stream().filter(ServiceExtra::isActive).map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ServiceExtraResponse add(String email, Long serviceId, ServiceExtraRequest request) {
        ArtistService service = getServiceVerifyOwner(email, serviceId);
        ServiceExtra extra = ServiceExtra.builder()
                .service(service)
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .sortOrder(request.getSortOrder())
                .isActive(request.isActive())
                .build();
        return toResponse(repo.save(extra));
    }

    @Override
    @Transactional
    public ServiceExtraResponse update(String email, Long serviceId, Long extraId, ServiceExtraRequest request) {
        ServiceExtra extra = repo.findById(extraId)
                .orElseThrow(() -> ResourceNotFoundException.of("ServiceExtra", extraId));
        if (!extra.getService().getId().equals(serviceId)) {
            throw new BusinessException("Extra does not belong to service " + serviceId);
        }
        getServiceVerifyOwner(email, serviceId);
        extra.setTitle(request.getTitle());
        extra.setDescription(request.getDescription());
        extra.setPrice(request.getPrice());
        extra.setSortOrder(request.getSortOrder());
        extra.setActive(request.isActive());
        return toResponse(repo.save(extra));
    }

    @Override
    @Transactional
    public void delete(String email, Long serviceId, Long extraId) {
        ServiceExtra extra = repo.findById(extraId)
                .orElseThrow(() -> ResourceNotFoundException.of("ServiceExtra", extraId));
        if (!extra.getService().getId().equals(serviceId)) {
            throw new BusinessException("Extra does not belong to service " + serviceId);
        }
        getServiceVerifyOwner(email, serviceId);
        repo.delete(extra);
    }

    private ArtistService getServiceVerifyOwner(String email, Long serviceId) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ArtistProfile profile = artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found"));
        ArtistService service = artistServiceRepository.findById(serviceId)
                .orElseThrow(() -> ResourceNotFoundException.of("ArtistService", serviceId));
        if (!service.getArtistProfile().getId().equals(profile.getId())) {
            throw new AccessDeniedException("This service does not belong to you");
        }
        return service;
    }

    public ServiceExtraResponse toResponse(ServiceExtra e) {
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
