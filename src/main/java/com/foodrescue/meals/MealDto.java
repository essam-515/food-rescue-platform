package com.foodrescue.meals;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class MealDto {
    public record CreateMealRequest(
            @NotBlank(message = "Meal title is required") @Size(max=200) String title,
            @NotBlank(message = "Description is required") @Size(max=500) String description,
            @Min(value = 1, message = "Quantity must be at least 1") int quantity,
            @Pattern(regexp="^$|^/api/meals/images/[a-f0-9-]{36}$") String imageUrl,
            @NotNull(message = "Expiry time is required") @Future(message = "Expiry time must be in the future") Instant expiresAt,
            @Pattern(regexp="NEAREST|HIGHEST_RATING|LEAST_ORDERS") String matchingStrategy
    ) {}
}
