package com.artmarket.strategy;

import com.artmarket.entity.OrderStatus;
import org.springframework.stereotype.Component;

@Component
public class InProgressStrategy extends AbstractOrderStatusStrategy {

    @Override public OrderStatus getStatus()          { return OrderStatus.IN_PROGRESS; }
    @Override public OrderStatus submitForReview()    { return OrderStatus.WAITING_REVIEW; }
}
