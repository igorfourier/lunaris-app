package com.igor.lunaris.auth.dto;

import com.igor.lunaris.user.dto.UserResponse;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresInSeconds,
        UserResponse user
) {}
