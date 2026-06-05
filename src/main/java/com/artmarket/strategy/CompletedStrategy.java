package com.artmarket.strategy;

import com.artmarket.entity.OrderStatus;
import org.springframework.stereotype.Component;

// Terminal state — no transitions allowed
@Component
public class CompletedStrategy extends AbstractOrderStatusStrategy {
    @Override public OrderStatus getStatus() { return OrderStatus.COMPLETED; }
}
