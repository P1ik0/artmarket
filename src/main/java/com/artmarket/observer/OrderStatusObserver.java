package com.artmarket.observer;

import com.artmarket.entity.Order;
import com.artmarket.entity.OrderStatus;

/**
 * Observer pattern — notified whenever an order's status changes.
 * Register new observers to react to status changes without modifying OrderService.
 */
public interface OrderStatusObserver {
    void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus);
}
