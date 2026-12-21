package com.foodrescue.orders;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long mealId;

    @Column(nullable = false)
    private Long beneficiaryId;

    private Long volunteerId;

    @Column(nullable = false)
    private Integer portions;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.RESERVED;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Version
    private Long version;

    public Order() {
    }

    private OrderState resolveState() {
        switch (this.status) {
            case RESERVED:
                return new ReservedState();
            case IN_DELIVERY:
                return new InDeliveryState();
            case DELIVERED:
                return new DeliveredState();
            case CANCELLED:
                return new CancelledState();
            default:
                throw new IllegalStateException("Unknown order status: " + this.status);
        }
    }

    public void markAsPickedUp(Long volunteerId) {
        resolveState().pickup(this, volunteerId);
    }

    public void markAsDelivered() {
        resolveState().deliver(this);
    }

    public void cancelOrder() {
        resolveState().cancel(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMealId() {
        return mealId;
    }

    public void setMealId(Long mealId) {
        this.mealId = mealId;
    }

    public Long getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(Long beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public Long getVolunteerId() {
        return volunteerId;
    }

    public void setVolunteerId(Long volunteerId) {
        this.volunteerId = volunteerId;
    }

    public Integer getPortions() {
        return portions;
    }

    public void setPortions(Integer portions) {
        this.portions = portions;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
