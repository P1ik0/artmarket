package com.artmarket.strategy;

import com.artmarket.entity.OrderStatus;
import org.springframework.stereotype.Component;

@Component
public class PendingStrategy extends AbstractOrderStatusStrategy {

    @Override public OrderStatus getStatus() { return OrderStatus.PENDING; }
    @Override public OrderStatus accept()    { return OrderStatus.ACCEPTED; }
    @Override public OrderStatus decline()   { return OrderStatus.DECLINED; }
    @Override public OrderStatus cancel()    { return OrderStatus.CANCELLED; }
}
