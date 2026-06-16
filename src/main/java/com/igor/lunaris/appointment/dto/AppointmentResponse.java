package com.igor.lunaris.appointment.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentResponse(
        Long id,
        String customerName,
        String customerPhone,
        String customerEmail,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        String status,
        Long businessId,
        String businessName,
        Long serviceId,
        String serviceName,
        Long staffMemberId,
        String staffMemberName
) {}
