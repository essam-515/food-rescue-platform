package com.foodrescue.orders;

public interface OrderState {
    void pickup(Order order, Long volunteerId);
    void deliver(Order order);
    void cancel(Order order);
}
