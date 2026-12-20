package com.foodrescue.events;

import java.time.LocalDateTime;

public class MealCreatedEvent {

    private Long mealId;
    private Long donorId;
    private String title;
    private Integer quantity;
    private LocalDateTime expiresAt;

    public MealCreatedEvent() {
    }

    public MealCreatedEvent(Long mealId, Long donorId, String title, Integer quantity, LocalDateTime expiresAt) {
        this.mealId = mealId;
        this.donorId = donorId;
        this.title = title;
        this.quantity = quantity;
        this.expiresAt = expiresAt;
    }

    public Long getMealId() {
        return mealId;
    }

    public void setMealId(Long mealId) {
        this.mealId = mealId;
    }

    public Long getDonorId() {
        return donorId;
    }

    public void setDonorId(Long donorId) {
        this.donorId = donorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}
