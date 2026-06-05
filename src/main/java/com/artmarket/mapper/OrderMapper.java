package com.artmarket.mapper;

import com.artmarket.dto.response.OrderExtraResponse;
import com.artmarket.dto.response.OrderResponse;
import com.artmarket.entity.Order;
import com.artmarket.entity.OrderExtra;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        List<OrderExtraResponse> extras = order.getOrderExtras() == null ? List.of() :
                order.getOrderExtras().stream().map(this::orderExtraToResponse).toList();

        return OrderResponse.builder()
                .id(order.getId())
                .clientId(order.getClient().getId())
                .clientEmail(order.getClient().getEmail())
                .artistProfileId(order.getArtist().getId())
                .artistDisplayName(order.getArtist().getDisplayName())
                .serviceId(order.getService().getId())
                .serviceTitle(order.getService().getTitle())
                .serviceName(order.getService().getTitle())
                .price(order.getService().getPrice())
                .totalPrice(order.getTotalPrice() != null ? order.getTotalPrice() : order.getService().getPrice())
                .currency(order.getService().getCurrency())
                .status(order.getStatus())
                .description(order.getDescription())
                .paymentLink(order.getPaymentLink())
                .resultFileUrl(order.getResultFileUrl())
                .tosAccepted(order.isTosAccepted())
                .selectedExtras(extras)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    public List<OrderResponse> toResponseList(List<Order> orders) {
        return orders.stream().map(this::toResponse).toList();
    }

    private OrderExtraResponse orderExtraToResponse(OrderExtra oe) {
        return OrderExtraResponse.builder()
                .id(oe.getId())
                .extraId(oe.getExtra().getId())
                .title(oe.getTitle())
                .priceAtOrder(oe.getPriceAtOrder())
                .build();
    }
}
