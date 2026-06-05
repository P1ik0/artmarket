package com.artmarket.service.impl;

import com.artmarket.dto.request.QuickOrderRequestDto;
import com.artmarket.dto.response.QuickOrderResponse;
import com.artmarket.entity.*;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.BusinessException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.repository.ArtistProfileRepository;
import com.artmarket.repository.ArtistServiceRepository;
import com.artmarket.repository.QuickOrderRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.service.NotificationService;
import com.artmarket.service.QuickOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuickOrderServiceImpl implements QuickOrderService {

    private final QuickOrderRepository quickOrderRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final ArtistServiceRepository artistServiceRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public QuickOrderResponse create(QuickOrderRequestDto dto) {
        ArtistProfile artist = artistProfileRepository.findById(dto.getArtistId())
                .orElseThrow(() -> new ResourceNotFoundException("Artist not found"));

        if (!artist.isOpenForCommissions()) {
            throw new BusinessException("This artist is not currently open for commissions");
        }

        ArtistService service = null;
        if (dto.getServiceId() != null) {
            service = artistServiceRepository.findById(dto.getServiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Service not found"));
        }

        QuickOrderRequest request = QuickOrderRequest.builder()
                .artist(artist)
                .service(service)
                .clientEmail(dto.getClientEmail())
                .clientName(dto.getClientName())
                .description(dto.getDescription())
                .budget(dto.getBudget())
                .build();

        quickOrderRepository.save(request);

        String serviceInfo = service != null ? " for \"" + service.getTitle() + "\"" : "";
        notificationService.create(
                artist.getUser(),
                NotificationType.NEW_ORDER,
                "New quick order request from " + dto.getClientName() + " (" + dto.getClientEmail() + ")" + serviceInfo,
                "/dashboard.html#quick-orders"
        );

        return toResponse(request);
    }

    @Override
    public List<QuickOrderResponse> getMyRequests(String artistEmail) {
        ArtistProfile artist = getArtistByEmail(artistEmail);
        return quickOrderRepository.findByArtistIdOrderByCreatedAtDesc(artist.getId())
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public QuickOrderResponse updateStatus(Long id, QuickOrderStatus status, String artistEmail) {
        ArtistProfile artist = getArtistByEmail(artistEmail);
        QuickOrderRequest request = quickOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quick order request not found"));

        if (!request.getArtist().getId().equals(artist.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        request.setStatus(status);
        return toResponse(quickOrderRepository.save(request));
    }

    private ArtistProfile getArtistByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Artist profile not found"));
    }

    private QuickOrderResponse toResponse(QuickOrderRequest r) {
        return QuickOrderResponse.builder()
                .id(r.getId())
                .artistId(r.getArtist().getId())
                .artistDisplayName(r.getArtist().getDisplayName())
                .serviceId(r.getService() != null ? r.getService().getId() : null)
                .serviceTitle(r.getService() != null ? r.getService().getTitle() : null)
                .clientEmail(r.getClientEmail())
                .clientName(r.getClientName())
                .description(r.getDescription())
                .budget(r.getBudget())
                .status(r.getStatus())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
