package com.foodrescue.auth;

public class AuthDto {
    public record AuthResponse(
            String token,
            Long userId,
            String fullName,
            Role role
    ) {}
}
