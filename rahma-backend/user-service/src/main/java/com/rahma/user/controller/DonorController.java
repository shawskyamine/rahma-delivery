package com.rahma.user.controller;

import com.rahma.common.security.CurrentUser;
import com.rahma.user.dto.response.DonorProfileResponse;
import com.rahma.user.service.DonorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/donors")
public class DonorController {

    private final DonorService donorService;

    public DonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    @GetMapping("/me")
    public ResponseEntity<DonorProfileResponse> me(CurrentUser currentUser) {
        if (currentUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(donorService.getProfile(currentUser.userId()));
    }
}