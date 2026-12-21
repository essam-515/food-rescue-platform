package com.foodrescue.orders;

import com.foodrescue.auth.User;
import com.foodrescue.common.exception.InvalidStateTransitionException;
import com.foodrescue.orders.Order;
import com.foodrescue.routing.VolunteerProfile;

public interface OrderState {
    default void reserve(Order order, VolunteerProfile volunteer, User beneficiary) {
        throw new InvalidStateTransitionException("Cannot reserve order from state: " + order.getStatus());
    }
    default void startDelivery(Order order) {
        throw new InvalidStateTransitionException("Cannot start delivery from state: " + order.getStatus());
    }
    default void completeDelivery(Order order) {
        throw new InvalidStateTransitionException("Cannot complete delivery from state: " + order.getStatus());
    }
    default void cancel(Order order, String reason) {
        throw new InvalidStateTransitionException("Cannot cancel order from state: " + order.getStatus());
    }
}
