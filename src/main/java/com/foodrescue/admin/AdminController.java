package com.foodrescue.admin;

import com.foodrescue.auth.User;
import com.foodrescue.auth.UserRepository;
import com.foodrescue.common.exception.ResourceNotFoundException;
import com.foodrescue.meals.MealRepository;
import com.foodrescue.orders.OrderStatus;
import com.foodrescue.orders.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepo;
    private final MealRepository mealRepo;
    private final OrderRepository orderRepo;

    public AdminController(UserRepository userRepo, MealRepository mealRepo, OrderRepository orderRepo) {
        this.userRepo = userRepo;
        this.mealRepo = mealRepo;
        this.orderRepo = orderRepo;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        long totalUsers = userRepo.count();
        long totalMeals = mealRepo.count();
        long deliveredOrders = orderRepo.findByStatus(OrderStatus.DELIVERED).size();
        long activeOrders = 0
                + orderRepo.findByStatus(OrderStatus.RESERVED).size()
                + orderRepo.findByStatus(OrderStatus.IN_DELIVERY).size();
        return ResponseEntity.ok(Map.of(
                "totalUsers", totalUsers,
                "totalMeals", totalMeals,
                "deliveredOrders", deliveredOrders,
                "activeOrders", activeOrders
        ));
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> listUsers() {
        return ResponseEntity.ok(userRepo.findAll());
    }

    @PatchMapping("/users/{id}/toggle-active")
    public ResponseEntity<User> toggleUser(@PathVariable Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        if (user.getRole() == com.foodrescue.auth.Role.ADMIN)
            throw new com.foodrescue.common.exception.BusinessException("Administrator status is protected.");
        user.setActive(!user.isActive());
        return ResponseEntity.ok(userRepo.save(user));
    }
}

