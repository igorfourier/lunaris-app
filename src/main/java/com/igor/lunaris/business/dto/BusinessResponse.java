package com.igor.lunaris.business.dto;

public record BusinessResponse(
        Long id,
        String name,
        String description,
        String publicSlug,
        String publicUrl,
        String contactEmail,
        String contactPhone,
        boolean active,
        boolean enableStaffSelection,
        int slotDurationMinutes,
        boolean requireServiceDuration,
        boolean requireServicePrice,
        Long ownerId
) {}
