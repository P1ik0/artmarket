package com.artmarket.service.impl;

import com.artmarket.dto.request.OrderRequest;
import com.artmarket.dto.request.OrderStatusRequest;
import com.artmarket.dto.request.ResultFileRequest;
import com.artmarket.dto.response.OrderResponse;
import com.artmarket.entity.*;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.BusinessException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.mapper.OrderMapper;
import com.artmarket.observer.OrderEventPublisher;
import com.artmarket.repository.*;
import com.artmarket.service.ArtistProfileService;
import com.artmarket.service.NotificationService;
import com.artmarket.service.OrderService;
import com.artmarket.strategy.OrderStatusContext;
import com.artmarket.strategy.OrderStatusStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final ArtistServiceRepository artistServiceRepository;
    private final ServiceExtraRepository serviceExtraRepository;
    private final OrderMapper orderMapper;
    private final OrderStatusContext statusContext;
    private final OrderEventPublisher eventPublisher;
    private final ArtistProfileService artistProfileService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public OrderResponse createOrder(String clientEmail, OrderRequest request) {
        User client = getUserByEmail(clientEmail);

        ArtistService artistService = artistServiceRepository.findById(request.getServiceId())
                .orElseThrow(() -> ResourceNotFoundException.of("ArtistService", request.getServiceId()));

        if (!artistService.isActive()) {
            throw new BusinessException("This service is not available");
        }

        ArtistProfile artistProfile = artistService.getArtistProfile();

        if (!artistProfile.isOpenForCommissions()) {
            throw new BusinessException("This artist is not currently accepting new commissions");
        }

        if (artistProfile.getUser().getId().equals(client.getId())) {
            throw new BusinessException("You cannot order your own services");
        }

        if (artistProfile.getTosText() != null && !artistProfile.getTosText().isBlank() && !request.isTosAccepted()) {
            throw new BusinessException("You must accept the artist's Terms of Service before placing an order");
        }

        BigDecimal totalPrice = artistService.getPrice();
        List<ServiceExtra> validatedExtras = new ArrayList<>();
        if (request.getSelectedExtraIds() != null && !request.getSelectedExtraIds().isEmpty()) {
            for (Long extraId : request.getSelectedExtraIds()) {
                ServiceExtra extra = serviceExtraRepository.findById(extraId)
                        .orElseThrow(() -> ResourceNotFoundException.of("ServiceExtra", extraId));
                if (!extra.getService().getId().equals(artistService.getId())) {
                    throw new BusinessException("Extra " + extraId + " does not belong to this service");
                }
                if (!extra.isActive()) {
                    throw new BusinessException("Extra " + extraId + " is not available");
                }
                validatedExtras.add(extra);
                totalPrice = totalPrice.add(extra.getPrice());
            }
        }

        Order order = Order.builder()
                .client(client)
                .artist(artistProfile)
                .service(artistService)
                .description(request.getDescription())
                .status(OrderStatus.PENDING)
                .totalPrice(totalPrice)
                .tosAccepted(request.isTosAccepted())
                .build();

        List<OrderExtra> orderExtras = validatedExtras.stream()
                .map(extra -> OrderExtra.builder()
                        .order(order)
                        .extra(extra)
                        .title(extra.getTitle())
                        .priceAtOrder(extra.getPrice())
                        .build())
                .collect(java.util.stream.Collectors.toList());
        order.setOrderExtras(orderExtras);

        orderRepository.save(order);

        notificationService.create(
                artistProfile.getUser(),
                NotificationType.NEW_ORDER,
                "New order from " + client.getEmail() + " for \"" + artistService.getTitle() + "\"",
                "/order-detail.html?id=" + order.getId()
        );

        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getClientOrders(String clientEmail) {
        User client = getUserByEmail(clientEmail);
        return orderMapper.toResponseList(orderRepository.findByClientIdOrderByCreatedAtDesc(client.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(String email, Long orderId) {
        Order order = getOrderAndVerifyAccess(email, orderId);
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(String clientEmail, Long orderId) {
        User client = getUserByEmail(clientEmail);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", orderId));

        if (!order.getClient().getId().equals(client.getId())) {
            throw new AccessDeniedException("You can only cancel your own orders");
        }

        OrderStatus oldStatus = order.getStatus();
        OrderStatusStrategy strategy = statusContext.getStrategy(oldStatus);
        OrderStatus newStatus = strategy.cancel();

        order.setStatus(newStatus);
        orderRepository.save(order);
        eventPublisher.publish(order, oldStatus, newStatus);

        if (oldStatus == OrderStatus.ACCEPTED || oldStatus == OrderStatus.IN_PROGRESS
                || oldStatus == OrderStatus.WAITING_REVIEW) {
            decrementSlot(order.getArtist());
        }

        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getArtistOrders(String artistEmail) {
        User artist = getUserByEmail(artistEmail);
        ArtistProfile profile = artistProfileRepository.findByUserId(artist.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found"));
        return orderMapper.toResponseList(orderRepository.findByArtistIdOrderByCreatedAtDesc(profile.getId()));
    }

    @Override
    @Transactional
    public OrderResponse acceptOrder(String artistEmail, Long orderId) {
        Order order = getArtistOrder(artistEmail, orderId);
        OrderStatus oldStatus = order.getStatus();
        OrderStatus newStatus = statusContext.getStrategy(oldStatus).accept();
        order.setStatus(newStatus);
        orderRepository.save(order);
        eventPublisher.publish(order, oldStatus, newStatus);

        ArtistProfile profile = order.getArtist();
        profile.setCommissionSlotsUsed(profile.getCommissionSlotsUsed() + 1);
        if (profile.getCommissionSlotsUsed() >= profile.getCommissionSlotsTotal()) {
            profile.setOpenForCommissions(false);
        }
        artistProfileRepository.save(profile);

        notificationService.create(
                order.getClient(),
                NotificationType.ORDER_ACCEPTED,
                "Your order \"" + order.getService().getTitle() + "\" has been accepted!",
                "/order-detail.html?id=" + order.getId()
        );
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse declineOrder(String artistEmail, Long orderId) {
        Order order = getArtistOrder(artistEmail, orderId);
        OrderStatus oldStatus = order.getStatus();
        OrderStatus newStatus = statusContext.getStrategy(oldStatus).decline();
        order.setStatus(newStatus);
        orderRepository.save(order);
        eventPublisher.publish(order, oldStatus, newStatus);
        if (oldStatus == OrderStatus.ACCEPTED || oldStatus == OrderStatus.IN_PROGRESS
                || oldStatus == OrderStatus.WAITING_REVIEW) {
            decrementSlot(order.getArtist());
        }
        notificationService.create(
                order.getClient(),
                NotificationType.ORDER_DECLINED,
                "Your order \"" + order.getService().getTitle() + "\" was declined.",
                "/order-detail.html?id=" + order.getId()
        );
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse changeStatus(String artistEmail, Long orderId, OrderStatusRequest request) {
        Order order = getArtistOrder(artistEmail, orderId);
        OrderStatus oldStatus = order.getStatus();
        OrderStatusStrategy strategy = statusContext.getStrategy(oldStatus);

        OrderStatus newStatus = switch (request.getStatus()) {
            case IN_PROGRESS    -> strategy.startProgress();
            case WAITING_REVIEW -> strategy.submitForReview();
            default -> throw new BusinessException("Cannot set status to " + request.getStatus() + " via this endpoint");
        };

        order.setStatus(newStatus);
        orderRepository.save(order);
        eventPublisher.publish(order, oldStatus, newStatus);

        notificationService.create(
                order.getClient(),
                NotificationType.ORDER_STATUS_CHANGED,
                "Order \"" + order.getService().getTitle() + "\" status changed to " + newStatus.name(),
                "/order-detail.html?id=" + order.getId()
        );

        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse uploadResult(String artistEmail, Long orderId, ResultFileRequest request) {
        Order order = getArtistOrder(artistEmail, orderId);

        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.WAITING_REVIEW
                || order.getStatus() == OrderStatus.IN_PROGRESS) {
            order.setResultFileUrl(request.getResultFileUrl());
            orderRepository.save(order);
            return orderMapper.toResponse(order);
        }
        throw new BusinessException("Can only upload result when order is IN_PROGRESS or WAITING_REVIEW");
    }

    private void decrementSlot(ArtistProfile profile) {
        profile.setCommissionSlotsUsed(Math.max(0, profile.getCommissionSlotsUsed() - 1));
        artistProfileRepository.save(profile);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private Order getArtistOrder(String artistEmail, Long orderId) {
        User artist = getUserByEmail(artistEmail);
        ArtistProfile profile = artistProfileRepository.findByUserId(artist.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found"));
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", orderId));
        if (!order.getArtist().getId().equals(profile.getId())) {
            throw new AccessDeniedException("This order does not belong to you");
        }
        return order;
    }

    private Order getOrderAndVerifyAccess(String email, Long orderId) {
        User user = getUserByEmail(email);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", orderId));

        boolean isClient = order.getClient().getId().equals(user.getId());
        boolean isArtist = artistProfileRepository.findByUserId(user.getId())
                .map(p -> p.getId().equals(order.getArtist().getId()))
                .orElse(false);

        if (!isClient && !isArtist) {
            throw new AccessDeniedException("You are not a participant of this order");
        }
        return order;
    }

    private Order getOrderAndVerifyClientAccess(String clientEmail, Long orderId) {
        User client = getUserByEmail(clientEmail);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", orderId));
        if (!order.getClient().getId().equals(client.getId())) {
            throw new AccessDeniedException("You are not the client of this order");
        }
        return order;
    }

    @Override
    @Transactional
    public OrderResponse approveOrder(String clientEmail, Long orderId) {
        Order order = getOrderAndVerifyClientAccess(clientEmail, orderId);
        OrderStatus oldStatus = order.getStatus();
        OrderStatus newStatus = statusContext.getStrategy(oldStatus).complete();
        order.setStatus(newStatus);
        orderRepository.save(order);
        eventPublisher.publish(order, oldStatus, newStatus);

        ArtistProfile profile = order.getArtist();
        profile.setTotalOrders(profile.getTotalOrders() + 1);
        profile.setCommissionSlotsUsed(Math.max(0, profile.getCommissionSlotsUsed() - 1));
        artistProfileRepository.save(profile);
        artistProfileService.recalculateRating(profile.getId());

        notificationService.create(
                profile.getUser(),
                NotificationType.ORDER_COMPLETED,
                "Client approved order \"" + order.getService().getTitle() + "\"! You can now receive a review.",
                "/order-detail.html?id=" + order.getId()
        );
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse requestRevision(String clientEmail, Long orderId) {
        Order order = getOrderAndVerifyClientAccess(clientEmail, orderId);
        OrderStatus oldStatus = order.getStatus();
        OrderStatus newStatus = statusContext.getStrategy(oldStatus).startProgress();
        order.setStatus(newStatus);
        orderRepository.save(order);
        eventPublisher.publish(order, oldStatus, newStatus);

        notificationService.create(
                order.getArtist().getUser(),
                NotificationType.ORDER_STATUS_CHANGED,
                "Client requested a revision on \"" + order.getService().getTitle() + "\"",
                "/order-detail.html?id=" + order.getId()
        );
        return orderMapper.toResponse(order);
    }
}
