package com.foodrescue.orders;

public class CancelledState implements OrderState {

    @Override
    public void pickup(Order order, Long volunteerId) {
        throw new IllegalStateException("Cannot pick up a cancelled order.");
    }

    @Override
    public void deliver(Order order) {
        throw new IllegalStateException("Cannot deliver a cancelled order.");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Order is already cancelled.");
    }
}
