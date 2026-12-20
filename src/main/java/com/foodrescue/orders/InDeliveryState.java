package com.foodrescue.orders;

public class InDeliveryState implements OrderState {

    @Override
    public void pickup(Order order, Long volunteerId) {
        throw new IllegalStateException("Order is already picked up and in delivery.");
    }

    @Override
    public void deliver(Order order) {
        order.setStatus(OrderStatus.DELIVERED);
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Cannot cancel an order that is currently in delivery.");
    }
}
