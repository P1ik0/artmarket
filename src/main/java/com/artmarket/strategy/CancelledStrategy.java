package com.artmarket.strategy;

import com.artmarket.entity.OrderStatus;
import org.springframework.stereotype.Component;

@Component
public class CancelledStrategy extends AbstractOrderStatusStrategy {
    @Override public OrderStatus getStatus() { return OrderStatus.CANCELLED; }
}
