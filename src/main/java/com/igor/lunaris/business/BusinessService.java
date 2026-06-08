package com.igor.lunaris.business;

import com.igor.lunaris.business.dto.BusinessResponse;
import com.igor.lunaris.business.dto.CreateBusinessRequest;
import com.igor.lunaris.business.dto.UpdateBusinessRequest;
import com.igor.lunaris.common.exception.ForbiddenException;
import com.igor.lunaris.common.exception.ResourceNotFoundException;
import com.igor.lunaris.common.util.SlugUtil;
import com.igor.lunaris.security.CurrentUser;
import com.igor.lunaris.user.User;
import com.igor.lunaris.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;
    private final BusinessMapper businessMapper;

    @Transactional
    public BusinessResponse createBusiness(CurrentUser currentUser, CreateBusinessRequest request) {
        User owner = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String slug = generateUniqueSlug(request.name());

        Business business = Business.builder()
                .name(request.name())
                .description(request.description())
                .publicSlug(slug)
                .contactEmail(request.contactEmail())
                .contactPhone(request.contactPhone())
                .active(true)
                .owner(owner)
                .build();

        businessRepository.save(business);
        log.info("Business created: {} by user {}", business.getId(), currentUser.id());

        return businessMapper.toResponse(business);
    }

    @Transactional(readOnly = true)
    public List<BusinessResponse> getMyBusinesses(CurrentUser currentUser) {
        return businessRepository.findByOwnerId(currentUser.id()).stream()
                .map(businessMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BusinessResponse getBusinessById(CurrentUser currentUser, Long businessId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        validateOwnership(business, currentUser.id());
        return businessMapper.toResponse(business);
    }

    @Transactional
    public BusinessResponse updateBusiness(CurrentUser currentUser, Long businessId, UpdateBusinessRequest request) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        validateOwnership(business, currentUser.id());

        if (request.name() != null && !request.name().isBlank()) {
            business.setName(request.name());
        }
        if (request.description() != null) {
            business.setDescription(request.description());
        }
        if (request.contactEmail() != null) {
            business.setContactEmail(request.contactEmail());
        }
        if (request.contactPhone() != null) {
            business.setContactPhone(request.contactPhone());
        }
        if (request.active() != null) {
            business.setActive(request.active());
        }
        if (request.enableStaffSelection() != null) {
            business.setEnableStaffSelection(request.enableStaffSelection());
        }
        if (request.slotDurationMinutes() != null && request.slotDurationMinutes() > 0) {
            business.setSlotDurationMinutes(request.slotDurationMinutes());
        }
        if (request.requireServiceDuration() != null) {
            business.setRequireServiceDuration(request.requireServiceDuration());
        }
        if (request.requireServicePrice() != null) {
            business.setRequireServicePrice(request.requireServicePrice());
        }

        businessRepository.save(business);
        log.info("Business updated: {}", businessId);

        return businessMapper.toResponse(business);
    }

    @Transactional
    public void deleteBusiness(CurrentUser currentUser, Long businessId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        validateOwnership(business, currentUser.id());

        businessRepository.delete(business);
        log.info("Business deleted: {}", businessId);
    }

    private String generateUniqueSlug(String name) {
        String baseSlug = SlugUtil.generateSlug(name);
        String slug = baseSlug;
        int counter = 1;

        while (businessRepository.existsByPublicSlug(slug)) {
            slug = baseSlug + "-" + counter;
            counter++;
        }

        return slug;
    }

    private void validateOwnership(Business business, Long userId) {
        if (!business.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("You don't have permission to access this business");
        }
    }

    @Transactional(readOnly = true)
    public Business getBusinessEntityById(Long businessId) {
        return businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
    }

    @Transactional(readOnly = true)
    public Business getBusinessEntityByIdAndValidateOwnership(Long businessId, Long userId) {
        Business business = getBusinessEntityById(businessId);
        validateOwnership(business, userId);
        return business;
    }
}
