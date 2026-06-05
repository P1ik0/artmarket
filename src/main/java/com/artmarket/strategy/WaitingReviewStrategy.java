package com.artmarket.strategy;

import com.artmarket.entity.OrderStatus;
import org.springframework.stereotype.Component;

@Component
public class WaitingReviewStrategy extends AbstractOrderStatusStrategy {

    @Override public OrderStatus getStatus()      { return OrderStatus.WAITING_REVIEW; }
    @Override public OrderStatus complete()       { return OrderStatus.COMPLETED; }
    @Override public OrderStatus startProgress()  { return OrderStatus.IN_PROGRESS; }
}
