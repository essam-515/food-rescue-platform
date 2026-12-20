package com.foodrescue.events;

import com.foodrescue.meals.Meal;
import org.springframework.context.ApplicationEvent;

public class MealCreatedEvent extends ApplicationEvent {
    private final Meal meal;
    private final Long orderId;
    private final String matchingStrategy;

    public MealCreatedEvent(Object source, Meal meal, Long orderId, String matchingStrategy) {
        super(source);
        this.meal = meal;
        this.orderId = orderId;
        this.matchingStrategy = matchingStrategy;
    }

    public Meal getMeal() { return meal; }
    public Long getOrderId() { return orderId; }
    public String getMatchingStrategy() { return matchingStrategy; }
}
