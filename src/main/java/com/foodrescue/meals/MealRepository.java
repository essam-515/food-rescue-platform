package com.foodrescue.meals;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MealRepository extends JpaRepository<Meal, Long> {
    List<Meal> findByStatusOrderByCreatedAtDesc(MealStatus status);
    List<Meal> findByDonorUserEmailOrderByCreatedAtDesc(String email);
}
