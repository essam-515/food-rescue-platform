package com.foodrescue.orders;

import com.foodrescue.common.exception.InvalidStateTransitionException;
import com.foodrescue.meals.Meal;
import com.foodrescue.orders.OrderStateFactory;
import com.foodrescue.routing.VolunteerProfile;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderStateMachineTest {

    @Test
    void shouldFollowHappyPathTransitions() {
        Meal meal = new Meal();
        Order order = new Order();
        order.setMeal(meal);
        order.setStatus(OrderStatus.AVAILABLE);

        VolunteerProfile volunteer = new VolunteerProfile();

        OrderStateFactory.from(order.getStatus()).reserve(order, volunteer, null);
        assertEquals(OrderStatus.RESERVED, order.getStatus());

        OrderStateFactory.from(order.getStatus()).startDelivery(order);
        assertEquals(OrderStatus.IN_DELIVERY, order.getStatus());

        OrderStateFactory.from(order.getStatus()).completeDelivery(order);
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        assertEquals(1, volunteer.getOrdersToday());
    }

    @Test
    void shouldRejectDoubleReservationOrInvalidTransition() {
        Meal meal = new Meal();
        Order order = new Order();
        order.setMeal(meal);
        order.setStatus(OrderStatus.RESERVED);

        assertThrows(InvalidStateTransitionException.class, () ->
                OrderStateFactory.from(order.getStatus()).reserve(order, new VolunteerProfile(), null));

        order.setStatus(OrderStatus.DELIVERED);
        assertThrows(InvalidStateTransitionException.class, () ->
                OrderStateFactory.from(order.getStatus()).cancel(order, "Too late"));
    }

    @Test
    void refusesCancellationInTransitAndPrematureDelivery() {
        Order order = new Order();
        order.setStatus(OrderStatus.RESERVED);
        assertThrows(InvalidStateTransitionException.class, () ->
                OrderStateFactory.from(order.getStatus()).completeDelivery(order));
        OrderStateFactory.from(order.getStatus()).startDelivery(order);
        assertThrows(InvalidStateTransitionException.class, () ->
                OrderStateFactory.from(order.getStatus()).cancel(order, "In transit"));
        assertEquals(OrderStatus.IN_DELIVERY, order.getStatus());
    }
}
