package com.igor.lunaris.schedule;

import com.igor.lunaris.schedule.dto.CreateScheduleRequest;
import com.igor.lunaris.schedule.dto.ScheduleResponse;
import com.igor.lunaris.schedule.dto.UpdateScheduleRequest;
import com.igor.lunaris.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses/{businessId}/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @PostMapping
    public ResponseEntity<ScheduleResponse> createSchedule(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId,
            @Valid @RequestBody CreateScheduleRequest request) {
        ScheduleResponse response = scheduleService.createSchedule(currentUser, businessId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ScheduleResponse>> getSchedulesByBusiness(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId) {
        List<ScheduleResponse> schedules = scheduleService.getSchedulesByBusiness(currentUser, businessId);
        return ResponseEntity.ok(schedules);
    }

    @PatchMapping("/{scheduleId}")
    public ResponseEntity<ScheduleResponse> updateSchedule(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId,
            @PathVariable Long scheduleId,
            @Valid @RequestBody UpdateScheduleRequest request) {
        ScheduleResponse response = scheduleService.updateSchedule(currentUser, businessId, scheduleId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(
            @AuthenticationPrincipal CurrentUser currentUser,
            @PathVariable Long businessId,
            @PathVariable Long scheduleId) {
        scheduleService.deleteSchedule(currentUser, businessId, scheduleId);
        return ResponseEntity.noContent().build();
    }
}
