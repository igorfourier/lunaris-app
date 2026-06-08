package com.igor.lunaris.staff;

import com.igor.lunaris.business.Business;
import com.igor.lunaris.business.BusinessRepository;
import com.igor.lunaris.common.exception.ForbiddenException;
import com.igor.lunaris.common.exception.ResourceNotFoundException;
import com.igor.lunaris.security.CurrentUser;
import com.igor.lunaris.staff.dto.CreateStaffMemberRequest;
import com.igor.lunaris.staff.dto.StaffMemberResponse;
import com.igor.lunaris.staff.dto.UpdateStaffMemberRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StaffMemberService {

    private final StaffMemberRepository staffMemberRepository;
    private final BusinessRepository businessRepository;

    @Transactional(readOnly = true)
    public List<StaffMemberResponse> getAllStaffMembers(Long businessId, CurrentUser currentUser) {
        Business business = getBusinessAndCheckOwnership(businessId, currentUser);
        
        return staffMemberRepository.findByBusinessId(businessId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StaffMemberResponse getStaffMember(Long businessId, Long staffId, CurrentUser currentUser) {
        getBusinessAndCheckOwnership(businessId, currentUser);
        
        StaffMember staff = staffMemberRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found"));
        
        if (!staff.getBusiness().getId().equals(businessId)) {
            throw new ForbiddenException("Staff member does not belong to this business");
        }
        
        return toResponse(staff);
    }

    @Transactional
    public StaffMemberResponse createStaffMember(Long businessId, CreateStaffMemberRequest request, CurrentUser currentUser) {
        Business business = getBusinessAndCheckOwnership(businessId, currentUser);
        
        StaffMember staff = StaffMember.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .active(true)
                .business(business)
                .build();
        
        staff = staffMemberRepository.save(staff);
        
        return toResponse(staff);
    }

    @Transactional
    public StaffMemberResponse updateStaffMember(Long businessId, Long staffId, UpdateStaffMemberRequest request, CurrentUser currentUser) {
        getBusinessAndCheckOwnership(businessId, currentUser);
        
        StaffMember staff = staffMemberRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found"));
        
        if (!staff.getBusiness().getId().equals(businessId)) {
            throw new ForbiddenException("Staff member does not belong to this business");
        }
        
        if (request.getName() != null) {
            staff.setName(request.getName());
        }
        if (request.getEmail() != null) {
            staff.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            staff.setPhone(request.getPhone());
        }
        if (request.getActive() != null) {
            staff.setActive(request.getActive());
        }
        
        staff = staffMemberRepository.save(staff);
        
        return toResponse(staff);
    }

    @Transactional
    public void deleteStaffMember(Long businessId, Long staffId, CurrentUser currentUser) {
        getBusinessAndCheckOwnership(businessId, currentUser);
        
        StaffMember staff = staffMemberRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found"));
        
        if (!staff.getBusiness().getId().equals(businessId)) {
            throw new ForbiddenException("Staff member does not belong to this business");
        }
        
        staffMemberRepository.delete(staff);
    }

    private Business getBusinessAndCheckOwnership(Long businessId, CurrentUser currentUser) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        
        if (!business.getOwner().getId().equals(currentUser.id())) {
            throw new ForbiddenException("You don't have permission to manage this business");
        }
        
        return business;
    }

    private StaffMemberResponse toResponse(StaffMember staff) {
        return StaffMemberResponse.builder()
                .id(staff.getId())
                .name(staff.getName())
                .email(staff.getEmail())
                .phone(staff.getPhone())
                .active(staff.isActive())
                .build();
    }
}
