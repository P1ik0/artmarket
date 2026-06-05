package com.artmarket.observer;

import com.artmarket.entity.Order;
import com.artmarket.entity.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Concrete observer — logs status transitions.
 * In a production app additional observers could send emails, push notifications, etc.
 */
@Component
public class StatusChangeLogger implements OrderStatusObserver {

    private static final Logger log = LoggerFactory.getLogger(StatusChangeLogger.class);

    @Override
    public void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        log.info("Order #{}: {} → {}", order.getId(), oldStatus, newStatus);
    }
}
