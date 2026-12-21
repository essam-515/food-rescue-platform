package com.foodrescue.orders;

public class DeliveredState implements OrderState {

    @Override
    public void pickup(Order order, Long volunteerId) {
        throw new IllegalStateException("Order has already been delivered.");
    }

    @Override
    public void deliver(Order order) {
        throw new IllegalStateException("Order has already been delivered.");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Cannot cancel an order that has already been delivered.");
    }
}
