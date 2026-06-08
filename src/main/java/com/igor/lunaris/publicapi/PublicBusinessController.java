package com.igor.lunaris.publicapi;

import com.igor.lunaris.publicapi.dto.AvailableSlotsResponse;
import com.igor.lunaris.publicapi.dto.PublicBusinessResponse;
import com.igor.lunaris.publicapi.dto.PublicStaffMemberResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicBusinessController {

    private final PublicBusinessService publicBusinessService;

    @GetMapping("/{slug}")
    public ResponseEntity<PublicBusinessResponse> getPublicBusiness(@PathVariable String slug) {
        PublicBusinessResponse response = publicBusinessService.getPublicBusiness(slug);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{slug}/staff")
    public ResponseEntity<List<PublicStaffMemberResponse>> getPublicStaffMembers(@PathVariable String slug) {
        List<PublicStaffMemberResponse> staff = publicBusinessService.getPublicStaffMembers(slug);
        return ResponseEntity.ok(staff);
    }

    @GetMapping("/{slug}/available-slots")
    public ResponseEntity<AvailableSlotsResponse> getAvailableSlots(
            @PathVariable String slug,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long serviceId,
            @RequestParam(required = false) Long staffId) {
        AvailableSlotsResponse response = publicBusinessService.getAvailableSlots(slug, date, serviceId, staffId);
        return ResponseEntity.ok(response);
    }
}
