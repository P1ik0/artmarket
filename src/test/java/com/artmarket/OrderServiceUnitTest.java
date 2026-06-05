package com.artmarket;

import com.artmarket.dto.request.OrderRequest;
import com.artmarket.dto.response.OrderResponse;
import com.artmarket.entity.*;
import com.artmarket.exception.BusinessException;
import com.artmarket.mapper.OrderMapper;
import com.artmarket.observer.OrderEventPublisher;
import com.artmarket.repository.*;
import com.artmarket.service.ArtistProfileService;
import com.artmarket.service.impl.OrderServiceImpl;
import com.artmarket.strategy.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceUnitTest {

    @Mock UserRepository userRepository;
    @Mock ArtistProfileRepository artistProfileRepository;
    @Mock ArtistServiceRepository artistServiceRepository;
    @Mock OrderRepository orderRepository;
    @Mock OrderMapper orderMapper;
    @Mock OrderStatusContext statusContext;
    @Mock OrderEventPublisher eventPublisher;
    @Mock ArtistProfileService artistProfileService;

    @InjectMocks
    OrderServiceImpl orderService;

    private User clientUser;
    private ArtistProfile artistProfile;
    private ArtistService artistService;

    @BeforeEach
    void setUp() {
        clientUser = User.builder().id(1L).email("client@test.com").role(Role.CLIENT).isActive(true).build();

        artistProfile = ArtistProfile.builder()
                .id(10L).displayName("Artist").avgRating(0.0).totalOrders(0).build();

        artistService = ArtistService.builder()
                .id(100L).artistProfile(artistProfile).title("Portrait")
                .price(BigDecimal.valueOf(50)).deliveryDays(7).isActive(true).build();
    }

    @Test
    void createOrder_saves_order_with_PENDING_status() {
        when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(clientUser));
        when(artistServiceRepository.findById(100L)).thenReturn(Optional.of(artistService));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(artistProfileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderMapper.toResponse(any())).thenReturn(OrderResponse.builder()
                .status(OrderStatus.PENDING).build());

        OrderRequest req = new OrderRequest();
        req.setServiceId(100L);
        req.setDescription("Draw me");

        OrderResponse result = orderService.createOrder("client@test.com", req);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(orderRepository).save(argThat(o -> o.getStatus() == OrderStatus.PENDING));
    }

    @Test
    void createOrder_throws_when_service_inactive() {
        artistService.setActive(false);
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(clientUser));
        when(artistServiceRepository.findById(100L)).thenReturn(Optional.of(artistService));

        OrderRequest req = new OrderRequest();
        req.setServiceId(100L);
        req.setDescription("desc");

        assertThatThrownBy(() -> orderService.createOrder("client@test.com", req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not available");
    }

    @Test
    void acceptOrder_transitions_PENDING_to_ACCEPTED() {
        User artistUser = User.builder().id(2L).email("artist@test.com").role(Role.ARTIST).build();
        Order order = Order.builder()
                .id(1L).client(clientUser).artist(artistProfile)
                .service(artistService).status(OrderStatus.PENDING).build();

        when(userRepository.findByEmail("artist@test.com")).thenReturn(Optional.of(artistUser));
        when(artistProfileRepository.findByUserId(2L)).thenReturn(Optional.of(artistProfile));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PendingStrategy pending = new PendingStrategy();
        when(statusContext.getStrategy(OrderStatus.PENDING)).thenReturn(pending);
        when(orderMapper.toResponse(any())).thenReturn(OrderResponse.builder()
                .status(OrderStatus.ACCEPTED).build());

        OrderResponse result = orderService.acceptOrder("artist@test.com", 1L);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.ACCEPTED);
        verify(eventPublisher).publish(any(), eq(OrderStatus.PENDING), eq(OrderStatus.ACCEPTED));
    }

    @Test
    void cancelOrder_only_allowed_in_PENDING() {
        Order order = Order.builder()
                .id(1L).client(clientUser).artist(artistProfile)
                .service(artistService).status(OrderStatus.IN_PROGRESS).build();

        when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(clientUser));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        InProgressStrategy strategy = new InProgressStrategy();
        when(statusContext.getStrategy(OrderStatus.IN_PROGRESS)).thenReturn(strategy);

        assertThatThrownBy(() -> orderService.cancelOrder("client@test.com", 1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void getArtistOrders_returns_only_own_orders() {
        User artistUser = User.builder().id(2L).email("artist@test.com").role(Role.ARTIST).build();
        Order order = Order.builder().id(5L).client(clientUser).artist(artistProfile)
                .service(artistService).status(OrderStatus.PENDING).build();

        when(userRepository.findByEmail("artist@test.com")).thenReturn(Optional.of(artistUser));
        when(artistProfileRepository.findByUserId(2L)).thenReturn(Optional.of(artistProfile));
        when(orderRepository.findByArtistIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(order));
        when(orderMapper.toResponseList(any())).thenReturn(List.of(
                OrderResponse.builder().id(5L).status(OrderStatus.PENDING).build()));

        List<OrderResponse> result = orderService.getArtistOrders("artist@test.com");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(5L);
    }
}
