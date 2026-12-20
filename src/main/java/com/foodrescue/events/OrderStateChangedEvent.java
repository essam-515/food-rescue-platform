package com.foodrescue.events;

import com.foodrescue.orders.OrderStatus;
import java.util.Set;

public record OrderStateChangedEvent(Long orderId, OrderStatus previousStatus,
                                     OrderStatus newStatus, Set<String> recipients) {
    public OrderStateChangedEvent {
        recipients = Set.copyOf(recipients);
    }
}
