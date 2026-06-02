package com.igor.lunaris.publicapi;

import com.igor.lunaris.business.Business;
import com.igor.lunaris.business.BusinessRepository;
import com.igor.lunaris.businessservice.BusinessServiceEntity;
import com.igor.lunaris.businessservice.BusinessServiceRepository;
import com.igor.lunaris.common.exception.ResourceNotFoundException;
import com.igor.lunaris.publicapi.dto.PublicBusinessResponse;
import com.igor.lunaris.publicapi.dto.PublicServiceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PublicBusinessService {

    private final BusinessRepository businessRepository;
    private final BusinessServiceRepository businessServiceRepository;

    @Transactional(readOnly = true)
    public PublicBusinessResponse getPublicBusiness(String slug) {
        Business business = businessRepository.findByPublicSlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        if (!business.isActive()) {
            throw new ResourceNotFoundException("Business not found");
        }

        List<BusinessServiceEntity> services = businessServiceRepository.findByBusinessIdAndActiveTrue(business.getId());

        List<PublicServiceResponse> serviceResponses = services.stream()
                .map(s -> new PublicServiceResponse(
                        s.getId(),
                        s.getName(),
                        s.getDescription(),
                        s.getDurationMinutes(),
                        s.getPrice()
                ))
                .toList();

        return new PublicBusinessResponse(
                business.getName(),
                business.getDescription(),
                business.getContactEmail(),
                business.getContactPhone(),
                serviceResponses
        );
    }
}
