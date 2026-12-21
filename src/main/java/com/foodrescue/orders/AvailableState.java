package com.foodrescue.orders;

import com.foodrescue.auth.User;
import com.foodrescue.meals.MealStatus;
import com.foodrescue.orders.OrderStatus;
import com.foodrescue.orders.Order;
import com.foodrescue.routing.VolunteerProfile;
import java.time.Instant;

public class AvailableState implements OrderState {
    @Override
    public void reserve(Order order, VolunteerProfile volunteer, User beneficiary) {
        order.setVolunteer(volunteer);
        order.setBeneficiary(beneficiary);
        order.setStatus(OrderStatus.RESERVED);
        order.setReservedAt(Instant.now());
        order.getMeal().setStatus(MealStatus.CLAIMED);
    }

    @Override
    public void cancel(Order order, String reason) {
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(Instant.now());
        order.setCancellationReason(reason);
        order.getMeal().setStatus(MealStatus.CANCELLED);
    }
}
