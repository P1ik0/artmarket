package com.artmarket.service.impl;

import com.artmarket.dto.request.ArtistServiceRequest;
import com.artmarket.dto.response.ArtistServiceResponse;
import com.artmarket.entity.ArtistProfile;
import com.artmarket.entity.ArtistService;
import com.artmarket.entity.User;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.mapper.ArtistServiceMapper;
import com.artmarket.repository.ArtistProfileRepository;
import com.artmarket.repository.ArtistServiceRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.service.ArtistListingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistListingServiceImpl implements ArtistListingService {

    private final ArtistServiceRepository artistServiceRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final UserRepository userRepository;
    private final ArtistServiceMapper artistServiceMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ArtistServiceResponse> findByArtist(Long artistProfileId) {
        return artistServiceMapper.toResponseList(
                artistServiceRepository.findByArtistProfileIdAndIsActiveTrue(artistProfileId));
    }

    @Override
    @Transactional
    public ArtistServiceResponse addService(String email, ArtistServiceRequest request) {
        ArtistProfile profile = getProfileByEmail(email);

        ArtistService service = ArtistService.builder()
                .artistProfile(profile)
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .deliveryDays(request.isDeadlineFlexible() ? null : request.getDeliveryDays())
                .deadlineFlexible(request.isDeadlineFlexible())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        artistServiceRepository.save(service);
        return artistServiceMapper.toResponse(service);
    }

    @Override
    @Transactional
    public ArtistServiceResponse updateService(String email, Long serviceId, ArtistServiceRequest request) {
        ArtistProfile profile = getProfileByEmail(email);

        ArtistService service = artistServiceRepository.findById(serviceId)
                .orElseThrow(() -> ResourceNotFoundException.of("ArtistService", serviceId));

        if (!service.getArtistProfile().getId().equals(profile.getId())) {
            throw new AccessDeniedException("You can only edit your own services");
        }

        service.setTitle(request.getTitle());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        if (request.getCurrency() != null) service.setCurrency(request.getCurrency());
        service.setDeadlineFlexible(request.isDeadlineFlexible());
        service.setDeliveryDays(request.isDeadlineFlexible() ? null : request.getDeliveryDays());
        if (request.getIsActive() != null) service.setActive(request.getIsActive());

        artistServiceRepository.save(service);
        return artistServiceMapper.toResponse(service);
    }

    @Override
    @Transactional
    public void deleteService(String email, Long serviceId) {
        ArtistProfile profile = getProfileByEmail(email);

        ArtistService service = artistServiceRepository.findById(serviceId)
                .orElseThrow(() -> ResourceNotFoundException.of("ArtistService", serviceId));

        if (!service.getArtistProfile().getId().equals(profile.getId())) {
            throw new AccessDeniedException("You can only delete your own services");
        }

        service.setActive(false);
        artistServiceRepository.save(service);
    }

    private ArtistProfile getProfileByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found"));
    }
}
