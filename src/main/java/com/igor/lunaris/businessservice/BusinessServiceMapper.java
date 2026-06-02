package com.igor.lunaris.businessservice;

import com.igor.lunaris.businessservice.dto.ServiceResponse;
import org.springframework.stereotype.Component;

@Component
public class BusinessServiceMapper {

    public ServiceResponse toResponse(BusinessServiceEntity service) {
        return new ServiceResponse(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getDurationMinutes(),
                service.getPrice(),
                service.isActive(),
                service.getBusiness().getId()
        );
    }
}
