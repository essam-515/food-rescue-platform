package com.foodrescue.auth;

import jakarta.validation.constraints.*;

public record RegisterRequest(
            @NotBlank(message = "Full name is required") @Size(max=150) String fullName,
            @Email(message = "Valid email is required") @NotBlank String email,
            @Size(min = 8, max = 72, message = "Password must be at least 8 characters") @NotBlank String password,
            @NotNull(message = "Role is required") Role role,
            @Size(max=30) String phone,
            @DecimalMin("-90") @DecimalMax("90") double latitude,
            @DecimalMin("-180") @DecimalMax("180") double longitude,
            @Size(max=200) String organizationName
    ) {}
