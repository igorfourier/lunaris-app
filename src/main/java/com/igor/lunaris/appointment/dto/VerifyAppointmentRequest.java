package com.igor.lunaris.appointment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VerifyAppointmentRequest(
        @NotBlank(message = "Verification code is required")
        @Size(min = 4, max = 10, message = "Code must be between 4 and 10 characters")
        String code
) {}
