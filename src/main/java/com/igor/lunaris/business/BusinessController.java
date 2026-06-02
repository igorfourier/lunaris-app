package com.igor.lunaris.business;

import com.igor.lunaris.business.dto.BusinessResponse;
import com.igor.lunaris.business.dto.CreateBusinessRequest;
import com.igor.lunaris.business.dto.UpdateBusinessRequest;
import com.igor.lunaris.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses")
@RequiredArgsConstructor
public class BusinessController {

    private final BusinessService businessService;

    @PostMapping
    public ResponseEntity<BusinessResponse> createBusiness(
            @AuthenticationPrincipal CurrentUser currentUser,
            @Valid @RequestBody CreateBusinessRequest request) {
        BusinessResponse response = businessService.createBusiness(currentUser, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<BusinessResponse>> getMyBusinesses(@AuthenticationPrincipal CurrentUser currentUser) {
        List<BusinessResponse> businesses = businessService.getMyBusinesses(currentUser);
        return ResponseEntity.ok(businesses);
    }

    @GetMapping("/{businessId}")
    public ResponseEntity<BusinessResponse> getBusinessById(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId) {
        BusinessResponse response = businessService.getBusinessById(currentUser, businessId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{businessId}")
    public ResponseEntity<BusinessResponse> updateBusiness(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId,
            @Valid @RequestBody UpdateBusinessRequest request) {
        BusinessResponse response = businessService.updateBusiness(currentUser, businessId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{businessId}")
    public ResponseEntity<Void> deleteBusiness(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId) {
        businessService.deleteBusiness(currentUser, businessId);
        return ResponseEntity.noContent().build();
    }
}
