package com.artmarket.strategy;

import com.artmarket.entity.OrderStatus;
import org.springframework.stereotype.Component;

@Component
public class AcceptedStrategy extends AbstractOrderStatusStrategy {

    @Override public OrderStatus getStatus()       { return OrderStatus.ACCEPTED; }
    @Override public OrderStatus startProgress()   { return OrderStatus.IN_PROGRESS; }
    @Override public OrderStatus cancel()          { return OrderStatus.CANCELLED; }
}
