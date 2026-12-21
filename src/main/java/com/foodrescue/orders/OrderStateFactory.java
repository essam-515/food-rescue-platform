package com.foodrescue.orders;

import com.foodrescue.orders.OrderStatus;

public final class OrderStateFactory {
    private OrderStateFactory() {}

    public static OrderState from(OrderStatus status) {
        return switch (status) {
            case AVAILABLE -> new AvailableState();
            case RESERVED -> new ReservedState();
            case IN_DELIVERY -> new InDeliveryState();
            case DELIVERED -> new DeliveredState();
            case CANCELLED -> new CancelledState();
        };
    }
}
