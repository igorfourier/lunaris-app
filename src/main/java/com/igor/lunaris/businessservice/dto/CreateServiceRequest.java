package com.igor.lunaris.businessservice.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateServiceRequest(
        @NotBlank(message = "Service name is required")
        @Size(max = 120, message = "Name must not exceed 120 characters")
        String name,

        @Size(max = 800, message = "Description must not exceed 800 characters")
        String description,

        @NotNull(message = "Duration is required")
        @Min(value = 5, message = "Duration must be at least 5 minutes")
        @Max(value = 480, message = "Duration must not exceed 480 minutes")
        Integer durationMinutes,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = true, message = "Price must be zero or positive")
        BigDecimal price
) {}
