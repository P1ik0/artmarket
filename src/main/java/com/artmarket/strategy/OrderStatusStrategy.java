package com.artmarket.strategy;

import com.artmarket.entity.OrderStatus;

/**
 * Strategy pattern — each concrete strategy defines which transitions
 * are valid from a given order status (Open/Closed principle:
 * new statuses add new strategies without touching existing code).
 */
public interface OrderStatusStrategy {
    OrderStatus getStatus();
    OrderStatus accept();
    OrderStatus decline();
    OrderStatus cancel();
    OrderStatus startProgress();
    OrderStatus submitForReview();
    OrderStatus complete();
}
