package com.foodrescue.meals;

import com.foodrescue.events.MealCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MealService {

    private final MealRepository mealRepository;
    private final ApplicationEventPublisher eventPublisher;

    public MealService(MealRepository mealRepository, ApplicationEventPublisher eventPublisher) {
        this.mealRepository = mealRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Meal createMeal(Meal meal) {
        if (meal.getQuantity() == null || meal.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (meal.getExpiresAt() == null || meal.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Expiration time must be in the future.");
        }

        meal.setStatus(MealStatus.AVAILABLE);
        meal.setCreatedAt(LocalDateTime.now());
        Meal savedMeal = mealRepository.save(meal);

        MealCreatedEvent event = new MealCreatedEvent(
                savedMeal.getId(),
                savedMeal.getDonorId(),
                savedMeal.getTitle(),
                savedMeal.getQuantity(),
                savedMeal.getExpiresAt()
        );
        eventPublisher.publishEvent(event);

        return savedMeal;
    }

    public List<Meal> getAvailableMeals() {
        return mealRepository.findByStatusAndExpiresAtAfter(MealStatus.AVAILABLE, LocalDateTime.now());
    }

    public List<Meal> getMealsByDonor(Long donorId) {
        return mealRepository.findByDonorIdOrderByCreatedAtDesc(donorId);
    }

    public Meal getMealById(Long id) {
        return mealRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Meal not found with id: " + id));
    }

    @Transactional
    public Meal cancelMeal(Long id) {
        Meal meal = getMealById(id);
        meal.setStatus(MealStatus.CANCELLED);
        return mealRepository.save(meal);
    }
}
