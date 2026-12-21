package com.foodrescue.orders;

import com.foodrescue.meals.MealStatus;
import com.foodrescue.orders.OrderStatus;
import com.foodrescue.orders.Order;
import java.time.Instant;

public class ReservedState implements OrderState {
    @Override
    public void startDelivery(Order order) {
        order.setStatus(OrderStatus.IN_DELIVERY);
        order.setPickedUpAt(Instant.now());
    }

    @Override
    public void cancel(Order order, String reason) {
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(Instant.now());
        order.setCancellationReason(reason);
        order.getMeal().setStatus(MealStatus.CANCELLED);
    }
}
