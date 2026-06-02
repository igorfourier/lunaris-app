package com.igor.lunaris.publicapi.dto;

import java.math.BigDecimal;

public record PublicServiceResponse(
        Long id,
        String name,
        String description,
        Integer durationMinutes,
        BigDecimal price
) {}
