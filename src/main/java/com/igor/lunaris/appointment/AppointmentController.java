package com.igor.lunaris.appointment;

import com.igor.lunaris.appointment.dto.*;
import com.igor.lunaris.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    // Owner endpoints
    @GetMapping("/api/businesses/{businessId}/appointments")
    public ResponseEntity<List<AppointmentResponse>> getBusinessAppointments(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId) {
        List<AppointmentResponse> appointments = appointmentService.getBusinessAppointments(currentUser, businessId);
        return ResponseEntity.ok(appointments);
    }

    @DeleteMapping("/api/businesses/{businessId}/appointments/{appointmentId}")
    public ResponseEntity<Void> cancelAppointmentByOwner(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId,
            @PathVariable Long appointmentId) {
        appointmentService.cancelAppointmentByOwner(currentUser, businessId, appointmentId);
        return ResponseEntity.noContent().build();
    }

    // Public endpoints
    @GetMapping("/api/public/{slug}/available-slots")
    public ResponseEntity<List<AvailableSlotResponse>> getAvailableSlots(
            @PathVariable String slug,
            @RequestParam Long serviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<AvailableSlotResponse> slots = appointmentService.getAvailableSlots(slug, serviceId, date);
        return ResponseEntity.ok(slots);
    }

    @PostMapping("/api/public/{slug}/appointments")
    public ResponseEntity<AppointmentResponse> createAppointment(
            @PathVariable String slug,
            @Valid @RequestBody CreateAppointmentRequest request) {
        AppointmentResponse response = appointmentService.createAppointmentPublic(slug, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/api/public/appointments/{appointmentId}/verify")
    public ResponseEntity<AppointmentResponse> verifyAndConfirmAppointment(
            @PathVariable Long appointmentId,
            @Valid @RequestBody VerifyAppointmentRequest request) {
        AppointmentResponse response = appointmentService.verifyAndConfirmAppointment(appointmentId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/public/appointments/{appointmentId}/resend-code")
    public ResponseEntity<Void> resendVerificationCode(@PathVariable Long appointmentId) {
        appointmentService.resendVerificationCode(appointmentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/public/appointments/{appointmentId}")
    public ResponseEntity<AppointmentResponse> getAppointmentById(@PathVariable Long appointmentId) {
        AppointmentResponse response = appointmentService.getAppointmentById(appointmentId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/api/public/appointments/{appointmentId}")
    public ResponseEntity<Void> cancelAppointmentByCustomer(@PathVariable Long appointmentId) {
        appointmentService.cancelAppointmentByCustomer(appointmentId);
        return ResponseEntity.noContent().build();
    }
}
