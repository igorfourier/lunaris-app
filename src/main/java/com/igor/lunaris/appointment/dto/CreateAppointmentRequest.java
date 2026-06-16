package com.igor.lunaris.appointment.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateAppointmentRequest(
        @NotNull(message = "Service ID is required")
        Long serviceId,

        @NotBlank(message = "Customer name is required")
        @Size(max = 120, message = "Customer name must not exceed 120 characters")
        String customerName,

        @NotBlank(message = "Customer phone is required")
        @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "Customer phone must be in E.164 format (example: +34600111222)")
        @Size(max = 30, message = "Customer phone must not exceed 30 characters")
        String customerPhone,

        @Email(message = "Customer email must be valid")
        @Size(max = 180, message = "Customer email must not exceed 180 characters")
        String customerEmail,

        @NotNull(message = "Date is required")
        @FutureOrPresent(message = "Date cannot be in the past")
        LocalDate date,

        @NotNull(message = "Start time is required")
        LocalTime startTime,
        
        Long staffMemberId
) {}
