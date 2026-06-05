package com.artmarket.service.impl;

import com.artmarket.dto.request.ReviewRequest;
import com.artmarket.dto.response.ReviewResponse;
import com.artmarket.entity.Order;
import com.artmarket.entity.OrderStatus;
import com.artmarket.entity.Review;
import com.artmarket.entity.User;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.BusinessException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.entity.NotificationType;
import com.artmarket.mapper.ReviewMapper;
import com.artmarket.repository.OrderRepository;
import com.artmarket.repository.ReviewRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.service.ArtistProfileService;
import com.artmarket.service.NotificationService;
import com.artmarket.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ArtistProfileService artistProfileService;
    private final NotificationService notificationService;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> findByArtist(Long artistProfileId) {
        return reviewMapper.toResponseList(
                reviewRepository.findByArtistIdOrderByCreatedAtDesc(artistProfileId));
    }

    @Override
    @Transactional
    public ReviewResponse createReview(String clientEmail, Long orderId, ReviewRequest request) {
        User client = userRepository.findByEmail(clientEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", orderId));

        if (!order.getClient().getId().equals(client.getId())) {
            throw new AccessDeniedException("You can only review your own orders");
        }

        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw new BusinessException("Review can only be left for a COMPLETED order");
        }

        if (reviewRepository.existsByOrderId(orderId)) {
            throw new BusinessException("A review already exists for this order");
        }

        Review review = Review.builder()
                .order(order)
                .client(client)
                .artist(order.getArtist())
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        reviewRepository.save(review);
        artistProfileService.recalculateRating(order.getArtist().getId());

        notificationService.create(
                order.getArtist().getUser(),
                NotificationType.NEW_REVIEW,
                client.getEmail() + " left a " + request.getRating() + "★ review on your order",
                "/order-detail.html?id=" + order.getId()
        );

        return reviewMapper.toResponse(review);
    }
}
