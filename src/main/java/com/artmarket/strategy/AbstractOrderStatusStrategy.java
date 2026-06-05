package com.artmarket.strategy;

import com.artmarket.entity.OrderStatus;
import com.artmarket.exception.BusinessException;

/**
 * Default implementations throw BusinessException for disallowed transitions.
 * Concrete strategies override only the methods they support.
 */
public abstract class AbstractOrderStatusStrategy implements OrderStatusStrategy {

    protected BusinessException invalidTransition(String action) {
        return new BusinessException(
                "Cannot perform '" + action + "' on order with status " + getStatus());
    }

    @Override public OrderStatus accept()          { throw invalidTransition("accept"); }
    @Override public OrderStatus decline()         { throw invalidTransition("decline"); }
    @Override public OrderStatus cancel()          { throw invalidTransition("cancel"); }
    @Override public OrderStatus startProgress()   { throw invalidTransition("startProgress"); }
    @Override public OrderStatus submitForReview() { throw invalidTransition("submitForReview"); }
    @Override public OrderStatus complete()        { throw invalidTransition("complete"); }
}
