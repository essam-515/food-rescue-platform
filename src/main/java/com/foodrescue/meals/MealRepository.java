package com.foodrescue.meals;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MealRepository extends JpaRepository<Meal, Long> {
    List<Meal> findByStatusAndExpiresAtAfter(MealStatus status, LocalDateTime now);
    List<Meal> findByDonorIdOrderByCreatedAtDesc(Long donorId);
}
