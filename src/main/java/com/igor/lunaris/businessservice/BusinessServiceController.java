package com.igor.lunaris.businessservice;

import com.igor.lunaris.businessservice.dto.CreateServiceRequest;
import com.igor.lunaris.businessservice.dto.ServiceResponse;
import com.igor.lunaris.businessservice.dto.UpdateServiceRequest;
import com.igor.lunaris.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses/{businessId}/services")
@RequiredArgsConstructor
public class BusinessServiceController {

    private final BusinessServiceService businessServiceService;

    @PostMapping
    public ResponseEntity<ServiceResponse> createService(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId,
            @Valid @RequestBody CreateServiceRequest request) {
        ServiceResponse response = businessServiceService.createService(currentUser, businessId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ServiceResponse>> getServicesByBusiness(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId) {
        List<ServiceResponse> services = businessServiceService.getServicesByBusiness(currentUser, businessId);
        return ResponseEntity.ok(services);
    }

    @GetMapping("/{serviceId}")
    public ResponseEntity<ServiceResponse> getServiceById(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId,
            @PathVariable Long serviceId) {
        ServiceResponse response = businessServiceService.getServiceById(currentUser, businessId, serviceId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{serviceId}")
    public ResponseEntity<ServiceResponse> updateService(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId,
            @PathVariable Long serviceId,
            @Valid @RequestBody UpdateServiceRequest request) {
        ServiceResponse response = businessServiceService.updateService(currentUser, businessId, serviceId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{serviceId}")
    public ResponseEntity<Void> deleteService(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId,
            @PathVariable Long serviceId) {
        businessServiceService.deleteService(currentUser, businessId, serviceId);
        return ResponseEntity.noContent().build();
    }
}
