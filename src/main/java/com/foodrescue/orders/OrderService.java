package com.foodrescue.orders;

import com.foodrescue.meals.Meal;
import com.foodrescue.meals.MealRepository;
import com.foodrescue.meals.MealStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MealRepository mealRepository;

    public OrderService(OrderRepository orderRepository, MealRepository mealRepository) {
        this.orderRepository = orderRepository;
        this.mealRepository = mealRepository;
    }

    @Transactional
    public Order createOrder(Long mealId, Long beneficiaryId, Integer portions) {
        if (portions == null || portions <= 0) {
            throw new IllegalArgumentException("Portions must be greater than zero.");
        }

        Meal meal = mealRepository.findById(mealId)
                .orElseThrow(() -> new IllegalArgumentException("Meal not found with id: " + mealId));

        if (meal.getStatus() != MealStatus.AVAILABLE) {
            throw new IllegalStateException("Meal is no longer available.");
        }

        if (meal.getExpiresAt().isBefore(LocalDateTime.now())) {
            meal.setStatus(MealStatus.EXPIRED);
            mealRepository.save(meal);
            throw new IllegalStateException("Meal has already expired.");
        }

        if (meal.getQuantity() < portions) {
            throw new IllegalStateException("Not enough portions available.");
        }

        int remaining = meal.getQuantity() - portions;
        meal.setQuantity(remaining);
        if (remaining == 0) {
            meal.setStatus(MealStatus.RESERVED);
        }
        mealRepository.save(meal);

        Order order = new Order();
        order.setMealId(mealId);
        order.setBeneficiaryId(beneficiaryId);
        order.setPortions(portions);
        order.setStatus(OrderStatus.RESERVED);
        order.setCreatedAt(LocalDateTime.now());

        return orderRepository.save(order);
    }
    @Transactional
    public Order acceptMeal(Long mealId, Long beneficiaryId, Long volunteerId) {
        if (volunteerId == null || beneficiaryId == null) {
            throw new IllegalArgumentException("Volunteer and beneficiary are required.");
        }

        Meal meal = mealRepository.findById(mealId)
                .orElseThrow(() -> new IllegalArgumentException("Meal not found."));

        if (meal.getStatus() != MealStatus.AVAILABLE || meal.getQuantity() <= 0) {
            throw new IllegalStateException("Meal is no longer available.");
        }

        Order order = createOrder(mealId, beneficiaryId, meal.getQuantity());
        order.setVolunteerId(volunteerId);
        return order;
    }
    @Transactional
    public Order pickupOrder(Long orderId, Long volunteerId) {
        Order order = getOrderById(orderId);
        order.markAsPickedUp(volunteerId);
        return orderRepository.save(order);
    }

    @Transactional
    public Order deliverOrder(Long orderId) {
        Order order = getOrderById(orderId);
        order.markAsDelivered();
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);
        order.cancelOrder();

        Meal meal = mealRepository.findById(order.getMealId())
                .orElseThrow(() -> new IllegalArgumentException("Meal not found with id: " + order.getMealId()));

        meal.setQuantity(meal.getQuantity() + order.getPortions());
        if (meal.getStatus() == MealStatus.RESERVED && meal.getExpiresAt().isAfter(LocalDateTime.now())) {
            meal.setStatus(MealStatus.AVAILABLE);
        }
        mealRepository.save(meal);

        return orderRepository.save(order);
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + id));
    }

    public List<Order> getOrdersByBeneficiary(Long beneficiaryId) {
        return orderRepository.findByBeneficiaryIdOrderByCreatedAtDesc(beneficiaryId);
    }

    public List<Order> getOrdersByVolunteer(Long volunteerId) {
        return orderRepository.findByVolunteerIdOrderByCreatedAtDesc(volunteerId);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
