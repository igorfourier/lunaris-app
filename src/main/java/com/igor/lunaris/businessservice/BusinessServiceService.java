package com.igor.lunaris.businessservice;

import com.igor.lunaris.business.Business;
import com.igor.lunaris.business.BusinessService;
import com.igor.lunaris.businessservice.dto.CreateServiceRequest;
import com.igor.lunaris.businessservice.dto.ServiceResponse;
import com.igor.lunaris.businessservice.dto.UpdateServiceRequest;
import com.igor.lunaris.common.exception.ResourceNotFoundException;
import com.igor.lunaris.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BusinessServiceService {

    private final BusinessServiceRepository businessServiceRepository;
    private final BusinessService businessService;
    private final BusinessServiceMapper businessServiceMapper;

    @Transactional
    public ServiceResponse createService(CurrentUser currentUser, Long businessId, CreateServiceRequest request) {
        Business business = businessService.getBusinessEntityByIdAndValidateOwnership(businessId, currentUser.id());

        // Validate required fields based on business configuration
        if (business.isRequireServiceDuration() && request.durationMinutes() == null) {
            throw new IllegalArgumentException("Duration is required for this business type");
        }
        if (business.isRequireServicePrice() && request.price() == null) {
            throw new IllegalArgumentException("Price is required for this business type");
        }

        BusinessServiceEntity serviceEntity = BusinessServiceEntity.builder()
                .name(request.name())
                .description(request.description())
                .durationMinutes(request.durationMinutes())
                .price(request.price())
                .active(true)
                .business(business)
                .build();

        businessServiceRepository.save(serviceEntity);
        log.info("Service created: {} for business {}", serviceEntity.getId(), businessId);

        return businessServiceMapper.toResponse(serviceEntity);
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> getServicesByBusiness(CurrentUser currentUser, Long businessId) {
        businessService.getBusinessEntityByIdAndValidateOwnership(businessId, currentUser.id());

        return businessServiceRepository.findByBusinessId(businessId).stream()
                .map(businessServiceMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServiceResponse getServiceById(CurrentUser currentUser, Long businessId, Long serviceId) {
        businessService.getBusinessEntityByIdAndValidateOwnership(businessId, currentUser.id());

        BusinessServiceEntity serviceEntity = businessServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));

        return businessServiceMapper.toResponse(serviceEntity);
    }

    @Transactional
    public ServiceResponse updateService(CurrentUser currentUser, Long businessId, Long serviceId, UpdateServiceRequest request) {
        businessService.getBusinessEntityByIdAndValidateOwnership(businessId, currentUser.id());

        BusinessServiceEntity serviceEntity = businessServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));

        if (request.name() != null && !request.name().isBlank()) {
            serviceEntity.setName(request.name());
        }
        if (request.description() != null) {
            serviceEntity.setDescription(request.description());
        }
        if (request.durationMinutes() != null) {
            serviceEntity.setDurationMinutes(request.durationMinutes());
        }
        if (request.price() != null) {
            serviceEntity.setPrice(request.price());
        }
        if (request.active() != null) {
            serviceEntity.setActive(request.active());
        }

        businessServiceRepository.save(serviceEntity);
        log.info("Service updated: {}", serviceId);

        return businessServiceMapper.toResponse(serviceEntity);
    }

    @Transactional
    public void deleteService(CurrentUser currentUser, Long businessId, Long serviceId) {
        businessService.getBusinessEntityByIdAndValidateOwnership(businessId, currentUser.id());

        BusinessServiceEntity serviceEntity = businessServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));

        businessServiceRepository.delete(serviceEntity);
        log.info("Service deleted: {}", serviceId);
    }

    @Transactional(readOnly = true)
    public BusinessServiceEntity getServiceEntityById(Long serviceId) {
        return businessServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));
    }
}
