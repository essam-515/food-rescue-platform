package com.foodrescue.orders;

public class ReservedState implements OrderState {

    @Override
    public void pickup(Order order, Long volunteerId) {
        if (volunteerId == null) {
            throw new IllegalArgumentException("Volunteer ID is required for pickup.");
        }
        if (order.getVolunteerId() != null && !order.getVolunteerId().equals(volunteerId)) {
    throw new IllegalStateException("This order is assigned to another volunteer.");
  }
        order.setVolunteerId(volunteerId);
        order.setStatus(OrderStatus.IN_DELIVERY);
    }

    @Override
    public void deliver(Order order) {
        throw new IllegalStateException("Order must be picked up before it can be delivered.");
    }

    @Override
    public void cancel(Order order) {
        order.setStatus(OrderStatus.CANCELLED);
    }
}
