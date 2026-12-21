package com.foodrescue.orders;

import com.foodrescue.auth.User;
import com.foodrescue.meals.Meal;
import com.foodrescue.routing.VolunteerProfile;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity(name = "RescueOrder")
@Table(name = "rescue_orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "meal_id", unique = true)
    private Meal meal;

    @ManyToOne
    @JoinColumn(name = "volunteer_id")
    private VolunteerProfile volunteer;

    @ManyToOne
    @JoinColumn(name = "beneficiary_id")
    @JsonIgnore
    private User beneficiary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.AVAILABLE;

    @Version
    private Long version;

    private Instant reservedAt;
    private Instant pickedUpAt;
    private Instant deliveredAt;
    private Instant cancelledAt;
    private String cancellationReason;

    public Set<String> participants() {
        Set<String> emails = new HashSet<>();
        emails.add(meal.getDonor().getUser().getEmail());
        if (volunteer != null) emails.add(volunteer.getUser().getEmail());
        if (beneficiary != null) emails.add(beneficiary.getEmail());
        return emails;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Meal getMeal() { return meal; }
    public void setMeal(Meal meal) { this.meal = meal; }
    public VolunteerProfile getVolunteer() { return volunteer; }
    public void setVolunteer(VolunteerProfile volunteer) { this.volunteer = volunteer; }
    public User getBeneficiary() { return beneficiary; }
    public void setBeneficiary(User beneficiary) { this.beneficiary = beneficiary; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public Long getVersion() { return version; }
    public Instant getReservedAt() { return reservedAt; }
    public void setReservedAt(Instant reservedAt) { this.reservedAt = reservedAt; }
    public Instant getPickedUpAt() { return pickedUpAt; }
    public void setPickedUpAt(Instant pickedUpAt) { this.pickedUpAt = pickedUpAt; }
    public Instant getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(Instant deliveredAt) { this.deliveredAt = deliveredAt; }
    public Instant getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(Instant cancelledAt) { this.cancelledAt = cancelledAt; }
    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
}
