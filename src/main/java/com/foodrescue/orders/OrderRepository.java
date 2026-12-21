package com.foodrescue.orders;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatusOrderByIdDesc(OrderStatus status);
    List<Order> findByVolunteerUserEmailOrderByIdDesc(String email);
    List<Order> findByMealDonorUserEmailOrderByIdDesc(String email);
    List<Order> findByBeneficiaryEmailOrderByIdDesc(String email);
}
