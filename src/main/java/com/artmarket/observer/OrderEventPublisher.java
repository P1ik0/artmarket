package com.artmarket.observer;

import com.artmarket.entity.Order;
import com.artmarket.entity.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Publisher in the Observer pattern — holds all registered observers
 * and fans out status-change events to each one.
 */
@Component
@RequiredArgsConstructor
public class OrderEventPublisher {

    private final List<OrderStatusObserver> observers;

    public void publish(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        observers.forEach(observer -> observer.onStatusChanged(order, oldStatus, newStatus));
    }
}
