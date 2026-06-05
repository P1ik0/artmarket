package com.artmarket.strategy;

import com.artmarket.entity.OrderStatus;
import com.artmarket.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Context for the Strategy pattern.
 * Resolves the correct OrderStatusStrategy for a given order status.
 */
@Component
public class OrderStatusContext {

    private final Map<OrderStatus, OrderStatusStrategy> strategies = new EnumMap<>(OrderStatus.class);

    public OrderStatusContext(List<OrderStatusStrategy> strategyList) {
        strategyList.forEach(s -> strategies.put(s.getStatus(), s));
    }

    public OrderStatusStrategy getStrategy(OrderStatus status) {
        OrderStatusStrategy strategy = strategies.get(status);
        if (strategy == null) {
            throw new BusinessException("No strategy found for status: " + status);
        }
        return strategy;
    }
}
