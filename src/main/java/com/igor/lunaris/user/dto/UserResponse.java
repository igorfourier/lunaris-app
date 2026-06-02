package com.igor.lunaris.user.dto;

public record UserResponse(
        Long id,
        String name,
        String email,
        String role,
        boolean emailVerified,
        boolean enabled
) {}
