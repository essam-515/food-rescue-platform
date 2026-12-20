package com.foodrescue.meals;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meals")
public class MealController {

    private final MealService mealService;

    public MealController(MealService mealService) {
        this.mealService = mealService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<Meal> createMeal(Authentication auth, @Valid @RequestBody MealDto.CreateMealRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mealService.createMeal(auth.getName(), req));
    }

    @GetMapping("/available")
    public ResponseEntity<List<Meal>> listAvailable() {
        return ResponseEntity.ok(mealService.listAvailableMeals());
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<List<Meal>> listMine(Authentication auth) {
        return ResponseEntity.ok(mealService.listDonorMeals(auth.getName()));
    }
}
