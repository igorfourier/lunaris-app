package com.igor.lunaris.publicapi;

import com.igor.lunaris.publicapi.dto.PublicBusinessResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
}
