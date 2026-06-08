package com.igor.lunaris.business;

import com.igor.lunaris.business.dto.BusinessResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class BusinessMapper {

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public BusinessResponse toResponse(Business business) {
        String publicUrl = frontendUrl + "/b/" + business.getPublicSlug();
        
        return new BusinessResponse(
                business.getId(),
                business.getName(),
                business.getDescription(),
                business.getPublicSlug(),
                publicUrl,
                business.getContactEmail(),
                business.getContactPhone(),
                business.isActive(),
                business.isEnableStaffSelection(),
                business.getSlotDurationMinutes(),
                business.isRequireServiceDuration(),
                business.isRequireServicePrice(),
                business.getOwner().getId()
        );
    }
}
