package com.artmarket.service.impl;

import com.artmarket.dto.request.ArtistPaymentMethodRequest;
import com.artmarket.dto.response.ArtistPaymentMethodResponse;
import com.artmarket.entity.ArtistPaymentMethod;
import com.artmarket.entity.ArtistProfile;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.repository.ArtistPaymentMethodRepository;
import com.artmarket.repository.ArtistProfileRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.service.ArtistPaymentMethodService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistPaymentMethodServiceImpl implements ArtistPaymentMethodService {

    private final ArtistPaymentMethodRepository repo;
    private final ArtistProfileRepository artistProfileRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ArtistPaymentMethodResponse> getMyMethods(String email) {
        ArtistProfile profile = getProfile(email);
        return toResponseList(repo.findByArtistProfileIdOrderBySortOrderAsc(profile.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArtistPaymentMethodResponse> getByArtistProfileId(Long artistProfileId) {
        return toResponseList(repo.findByArtistProfileIdOrderBySortOrderAsc(artistProfileId));
    }

    @Override
    @Transactional
    public ArtistPaymentMethodResponse add(String email, ArtistPaymentMethodRequest request) {
        ArtistProfile profile = getProfile(email);
        ArtistPaymentMethod m = ArtistPaymentMethod.builder()
                .artistProfile(profile)
                .label(request.getLabel())
                .details(request.getDetails())
                .sortOrder(request.getSortOrder())
                .build();
        return toResponse(repo.save(m));
    }

    @Override
    @Transactional
    public ArtistPaymentMethodResponse update(String email, Long id, ArtistPaymentMethodRequest request) {
        ArtistProfile profile = getProfile(email);
        ArtistPaymentMethod m = repo.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("PaymentMethod", id));
        if (!m.getArtistProfile().getId().equals(profile.getId())) {
            throw new AccessDeniedException("Not your payment method");
        }
        m.setLabel(request.getLabel());
        m.setDetails(request.getDetails());
        m.setSortOrder(request.getSortOrder());
        return toResponse(repo.save(m));
    }

    @Override
    @Transactional
    public void delete(String email, Long id) {
        ArtistProfile profile = getProfile(email);
        ArtistPaymentMethod m = repo.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("PaymentMethod", id));
        if (!m.getArtistProfile().getId().equals(profile.getId())) {
            throw new AccessDeniedException("Not your payment method");
        }
        repo.delete(m);
    }

    private ArtistProfile getProfile(String email) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found"));
    }

    private ArtistPaymentMethodResponse toResponse(ArtistPaymentMethod m) {
        return ArtistPaymentMethodResponse.builder()
                .id(m.getId())
                .label(m.getLabel())
                .details(m.getDetails())
                .sortOrder(m.getSortOrder())
                .build();
    }

    private List<ArtistPaymentMethodResponse> toResponseList(List<ArtistPaymentMethod> list) {
        return list.stream().map(this::toResponse).toList();
    }
}
