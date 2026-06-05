package com.artmarket;

import com.artmarket.dto.request.ReviewRequest;
import com.artmarket.dto.response.ReviewResponse;
import com.artmarket.entity.*;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.BusinessException;
import com.artmarket.mapper.ReviewMapper;
import com.artmarket.repository.OrderRepository;
import com.artmarket.repository.ReviewRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.service.ArtistProfileService;
import com.artmarket.service.impl.ReviewServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceUnitTest {

    @Mock ReviewRepository reviewRepository;
    @Mock OrderRepository orderRepository;
    @Mock UserRepository userRepository;
    @Mock ArtistProfileService artistProfileService;
    @Mock ReviewMapper reviewMapper;

    @InjectMocks
    ReviewServiceImpl reviewService;

    private User client;
    private ArtistProfile artistProfile;
    private ArtistService artistService;
    private Order completedOrder;

    @BeforeEach
    void setUp() {
        client = User.builder().id(1L).email("c@test.com").role(Role.CLIENT).build();

        artistProfile = ArtistProfile.builder()
                .id(10L).displayName("Artist").avgRating(0.0).totalOrders(0).build();

        artistService = ArtistService.builder()
                .id(100L).artistProfile(artistProfile).title("Test")
                .price(BigDecimal.TEN).deliveryDays(5).isActive(true).build();

        completedOrder = Order.builder()
                .id(1L).client(client).artist(artistProfile)
                .service(artistService).status(OrderStatus.COMPLETED).build();
    }

    @Test
    void createReview_succeeds_for_completed_order() {
        when(userRepository.findByEmail("c@test.com")).thenReturn(Optional.of(client));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(completedOrder));
        when(reviewRepository.existsByOrderId(1L)).thenReturn(false);
        when(reviewRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(reviewMapper.toResponse(any())).thenReturn(ReviewResponse.builder().rating(5).build());

        ReviewRequest req = new ReviewRequest();
        req.setRating(5);
        req.setComment("Great!");

        ReviewResponse result = reviewService.createReview("c@test.com", 1L, req);

        assertThat(result.getRating()).isEqualTo(5);
        verify(reviewRepository).save(any());
        verify(artistProfileService).recalculateRating(10L);
    }

    @Test
    void createReview_fails_when_order_not_completed() {
        completedOrder.setStatus(OrderStatus.IN_PROGRESS);
        when(userRepository.findByEmail("c@test.com")).thenReturn(Optional.of(client));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(completedOrder));

        assertThatThrownBy(() -> reviewService.createReview("c@test.com", 1L, new ReviewRequest()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("COMPLETED");
    }

    @Test
    void createReview_fails_when_review_already_exists() {
        when(userRepository.findByEmail("c@test.com")).thenReturn(Optional.of(client));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(completedOrder));
        when(reviewRepository.existsByOrderId(1L)).thenReturn(true);

        ReviewRequest req = new ReviewRequest();
        req.setRating(4);

        assertThatThrownBy(() -> reviewService.createReview("c@test.com", 1L, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void createReview_fails_when_wrong_client() {
        User other = User.builder().id(99L).email("other@test.com").role(Role.CLIENT).build();
        when(userRepository.findByEmail("other@test.com")).thenReturn(Optional.of(other));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(completedOrder));

        assertThatThrownBy(() -> reviewService.createReview("other@test.com", 1L, new ReviewRequest()))
                .isInstanceOf(AccessDeniedException.class);
    }
}
