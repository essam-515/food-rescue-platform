package com.foodrescue.meals;

import com.foodrescue.common.exception.ResourceNotFoundException;
import com.foodrescue.donors.DonorProfile;
import com.foodrescue.donors.DonorRepository;
import com.foodrescue.events.MealCreatedEvent;
import com.foodrescue.orders.OrderStatus;
import com.foodrescue.orders.Order;
import com.foodrescue.orders.OrderRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MealService {

    private final MealRepository mealRepo;
    private final DonorRepository donorRepo;
    private final OrderRepository orderRepo;
    private final ApplicationEventPublisher eventPublisher;

    public MealService(MealRepository mealRepo,
                       DonorRepository donorRepo,
                       OrderRepository orderRepo,
                       ApplicationEventPublisher eventPublisher) {
        this.mealRepo = mealRepo;
        this.donorRepo = donorRepo;
        this.orderRepo = orderRepo;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Meal createMeal(String donorEmail, MealDto.CreateMealRequest req) {
        DonorProfile donor = donorRepo.findByUserEmail(donorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found for: " + donorEmail));

        Meal meal = new Meal();
        meal.setDonor(donor);
        meal.setTitle(req.title());
        meal.setDescription(req.description());
        meal.setQuantity(req.quantity());
        meal.setImageUrl(req.imageUrl());
        meal.setExpiresAt(req.expiresAt());
        meal.setStatus(MealStatus.AVAILABLE);
        Meal savedMeal = mealRepo.save(meal);

        Order order = new Order();
        order.setMeal(savedMeal);
        order.setStatus(OrderStatus.AVAILABLE);
        Order savedOrder = orderRepo.save(order);

        String strategy = req.matchingStrategy() != null ? req.matchingStrategy() : "NEAREST";
        eventPublisher.publishEvent(new MealCreatedEvent(this, savedMeal, savedOrder.getId(), strategy));
        return savedMeal;
    }

    public List<Meal> listAvailableMeals() {
        return mealRepo.findByStatusOrderByCreatedAtDesc(MealStatus.AVAILABLE).stream()
                .filter(m -> m.getExpiresAt().isAfter(java.time.Instant.now())).toList();
    }

    public List<Meal> listDonorMeals(String donorEmail) {
        return mealRepo.findByDonorUserEmailOrderByCreatedAtDesc(donorEmail);
    }
}
