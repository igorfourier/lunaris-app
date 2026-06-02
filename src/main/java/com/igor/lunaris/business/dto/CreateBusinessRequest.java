package com.igor.lunaris.business.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateBusinessRequest(
        @NotBlank(message = "Business name is required")
        @Size(max = 120, message = "Name must not exceed 120 characters")
        String name,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @Email(message = "Contact email must be valid")
        @Size(max = 180, message = "Contact email must not exceed 180 characters")
        String contactEmail,

        @Size(max = 30, message = "Contact phone must not exceed 30 characters")
        String contactPhone
) {}
