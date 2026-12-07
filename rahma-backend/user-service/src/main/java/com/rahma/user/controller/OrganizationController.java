package com.rahma.user.controller;

import com.rahma.common.security.CurrentUser;
import com.rahma.user.dto.response.OrganizationResponse;
import com.rahma.user.entity.Organization;
import com.rahma.user.service.OrganizationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping
    public ResponseEntity<OrganizationResponse> create(CurrentUser currentUser,
                                                       @RequestBody Organization org) {
        if (currentUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.create(org));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(organizationService.get(id));
    }

    @GetMapping("/verified")
    public ResponseEntity<List<OrganizationResponse>> listVerified() {
        return ResponseEntity.ok(organizationService.listVerified());
    }

    @PatchMapping("/{id}/verify")
    public ResponseEntity<OrganizationResponse> verify(CurrentUser currentUser,
                                                       @PathVariable UUID id) {
        if (currentUser == null || !"PLATFORM_ADMIN".equals(currentUser.role())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(organizationService.verify(id));
    }
}