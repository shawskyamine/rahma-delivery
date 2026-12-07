package com.rahma.user.controller;

import com.rahma.common.security.CurrentUser;
import com.rahma.user.dto.request.UpdateAvailabilityRequest;
import com.rahma.user.dto.request.UpdateLocationRequest;
import com.rahma.user.dto.response.VolunteerProfileResponse;
import com.rahma.user.service.VolunteerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/volunteers")
public class VolunteerController {

    private final VolunteerService volunteerService;

    public VolunteerController(VolunteerService volunteerService) {
        this.volunteerService = volunteerService;
    }

    @PutMapping("/me/availability")
    public ResponseEntity<VolunteerProfileResponse> updateAvailability(CurrentUser currentUser,
                                                                        @Valid @RequestBody UpdateAvailabilityRequest req) {
        if (currentUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(volunteerService.updateAvailability(currentUser.userId(), req));
    }

    @PutMapping("/me/location")
    public ResponseEntity<VolunteerProfileResponse> updateLocation(CurrentUser currentUser,
                                                                    @Valid @RequestBody UpdateLocationRequest req) {
        if (currentUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(volunteerService.updateLocation(currentUser.userId(), req));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<VolunteerProfileResponse>> nearby(CurrentUser currentUser,
                                                                  @RequestParam double lat,
                                                                  @RequestParam double lng,
                                                                  @RequestParam(defaultValue = "10") int radiusKm) {
        if (currentUser == null || !currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(volunteerService.findNearby(lat, lng, radiusKm));
    }
}