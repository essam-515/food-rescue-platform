package com.foodrescue.meals;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/meals")
@CrossOrigin(origins = "*")
public class MealController {

    private final MealService mealService;

    public MealController(MealService mealService) {
        this.mealService = mealService;
    }

    @PostMapping
    public ResponseEntity<Meal> createMeal(@RequestBody Meal meal) {
        Meal created = mealService.createMeal(meal);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Meal>> getAvailableMeals() {
        return ResponseEntity.ok(mealService.getAvailableMeals());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Meal> getMealById(@PathVariable Long id) {
        return ResponseEntity.ok(mealService.getMealById(id));
    }

    @GetMapping("/donor/{donorId}")
    public ResponseEntity<List<Meal>> getMealsByDonor(@PathVariable Long donorId) {
        return ResponseEntity.ok(mealService.getMealsByDonor(donorId));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Meal> cancelMeal(@PathVariable Long id) {
        return ResponseEntity.ok(mealService.cancelMeal(id));
    }
}
