package com.igor.lunaris.publicapi.dto;

import java.util.List;

public record PublicBusinessResponse(
        String name,
        String description,
        String contactEmail,
        String contactPhone,
        boolean enableStaffSelection,
        int slotDurationMinutes,
        boolean requireServiceDuration,
        boolean requireServicePrice,
        List<PublicServiceResponse> services
) {}
