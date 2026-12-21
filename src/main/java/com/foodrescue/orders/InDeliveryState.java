package com.foodrescue.orders;

import com.foodrescue.orders.OrderStatus;
import com.foodrescue.orders.Order;
import java.time.Instant;

public class InDeliveryState implements OrderState {
    @Override
    public void completeDelivery(Order order) {
        order.setStatus(OrderStatus.DELIVERED);
        order.setDeliveredAt(Instant.now());
        if (order.getVolunteer() != null) {
            order.getVolunteer().setOrdersToday(order.getVolunteer().getOrdersToday() + 1);
        }
    }
}
