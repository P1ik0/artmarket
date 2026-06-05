package com.artmarket.service.impl;

import com.artmarket.dto.request.WipStageFeedbackRequest;
import com.artmarket.dto.request.WipStageUploadRequest;
import com.artmarket.dto.response.WipStageResponse;
import com.artmarket.entity.*;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.repository.*;
import com.artmarket.service.NotificationService;
import com.artmarket.service.WipStageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WipStageServiceImpl implements WipStageService {

    private final WipStageRepository wipStageRepository;
    private final OrderRepository orderRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional(readOnly = true)
    public List<WipStageResponse> getStages(String email, Long orderId) {
        getOrderVerifyParticipant(email, orderId);
        return wipStageRepository.findByOrderIdOrderByCreatedAtAsc(orderId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public WipStageResponse upload(String artistEmail, Long orderId, WipStageUploadRequest request) {
        User artist = getUser(artistEmail);
        ArtistProfile profile = artistProfileRepository.findByUserId(artist.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found"));
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", orderId));
        if (!order.getArtist().getId().equals(profile.getId())) {
            throw new AccessDeniedException("This order does not belong to you");
        }

        WipStage stage = WipStage.builder()
                .order(order)
                .stageName(request.getStageName())
                .fileUrl(request.getFileUrl())
                .note(request.getNote())
                .status(WipStageStatus.PENDING)
                .build();
        wipStageRepository.save(stage);

        notificationService.create(
                order.getClient(),
                NotificationType.ORDER_STATUS_CHANGED,
                "Artist uploaded a new WIP stage \"" + request.getStageName() + "\" for your order",
                "/order-detail.html?id=" + orderId
        );

        return toResponse(stage);
    }

    @Override
    @Transactional
    public WipStageResponse feedback(String clientEmail, Long orderId, Long wipId, WipStageFeedbackRequest request) {
        User client = getUser(clientEmail);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", orderId));
        if (!order.getClient().getId().equals(client.getId())) {
            throw new AccessDeniedException("This order does not belong to you");
        }

        WipStage stage = wipStageRepository.findById(wipId)
                .orElseThrow(() -> ResourceNotFoundException.of("WipStage", wipId));
        if (!stage.getOrder().getId().equals(orderId)) {
            throw new AccessDeniedException("WIP stage does not belong to this order");
        }

        stage.setStatus(request.getStatus());
        if (request.getNote() != null) stage.setNote(request.getNote());
        wipStageRepository.save(stage);

        String msg = request.getStatus() == WipStageStatus.APPROVED
                ? "Client approved stage \"" + stage.getStageName() + "\""
                : "Client requested changes on stage \"" + stage.getStageName() + "\"";
        notificationService.create(order.getArtist().getUser(), NotificationType.ORDER_STATUS_CHANGED, msg,
                "/order-detail.html?id=" + orderId);

        return toResponse(stage);
    }

    private Order getOrderVerifyParticipant(String email, Long orderId) {
        User user = getUser(email);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", orderId));
        boolean isClient = order.getClient().getId().equals(user.getId());
        boolean isArtist = artistProfileRepository.findByUserId(user.getId())
                .map(p -> p.getId().equals(order.getArtist().getId())).orElse(false);
        if (!isClient && !isArtist) throw new AccessDeniedException("Not a participant");
        return order;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private WipStageResponse toResponse(WipStage s) {
        return WipStageResponse.builder()
                .id(s.getId())
                .orderId(s.getOrder().getId())
                .stageName(s.getStageName())
                .fileUrl(s.getFileUrl())
                .status(s.getStatus())
                .note(s.getNote())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
