package com.foodrescue.orders;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByBeneficiaryIdOrderByCreatedAtDesc(Long beneficiaryId);
    List<Order> findByVolunteerIdOrderByCreatedAtDesc(Long volunteerId);
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByMealId(Long mealId);
}
