package com.igor.lunaris.staff;

import com.igor.lunaris.security.CurrentUser;
import com.igor.lunaris.staff.dto.CreateStaffMemberRequest;
import com.igor.lunaris.staff.dto.StaffMemberResponse;
import com.igor.lunaris.staff.dto.UpdateStaffMemberRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses/{businessId}/staff")
@RequiredArgsConstructor
public class StaffMemberController {

    private final StaffMemberService staffMemberService;

    @GetMapping
    public ResponseEntity<List<StaffMemberResponse>> getAllStaffMembers(
            @PathVariable Long businessId,
            @AuthenticationPrincipal CurrentUser currentUser) {
        List<StaffMemberResponse> staff = staffMemberService.getAllStaffMembers(businessId, currentUser);
        return ResponseEntity.ok(staff);
    }

    @GetMapping("/{staffId}")
    public ResponseEntity<StaffMemberResponse> getStaffMember(
            @PathVariable Long businessId,
            @PathVariable Long staffId,
            @AuthenticationPrincipal CurrentUser currentUser) {
        StaffMemberResponse staff = staffMemberService.getStaffMember(businessId, staffId, currentUser);
        return ResponseEntity.ok(staff);
    }

    @PostMapping
    public ResponseEntity<StaffMemberResponse> createStaffMember(
            @PathVariable Long businessId,
            @Valid @RequestBody CreateStaffMemberRequest request,
            @AuthenticationPrincipal CurrentUser currentUser) {
        StaffMemberResponse staff = staffMemberService.createStaffMember(businessId, request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(staff);
    }

    @PatchMapping("/{staffId}")
    public ResponseEntity<StaffMemberResponse> updateStaffMember(
            @PathVariable Long businessId,
            @PathVariable Long staffId,
            @Valid @RequestBody UpdateStaffMemberRequest request,
            @AuthenticationPrincipal CurrentUser currentUser) {
        StaffMemberResponse staff = staffMemberService.updateStaffMember(businessId, staffId, request, currentUser);
        return ResponseEntity.ok(staff);
    }

    @DeleteMapping("/{staffId}")
    public ResponseEntity<Void> deleteStaffMember(
            @PathVariable Long businessId,
            @PathVariable Long staffId,
            @AuthenticationPrincipal CurrentUser currentUser) {
        staffMemberService.deleteStaffMember(businessId, staffId, currentUser);
        return ResponseEntity.noContent().build();
    }
}
