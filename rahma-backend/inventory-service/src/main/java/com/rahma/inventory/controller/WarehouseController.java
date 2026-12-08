package com.rahma.inventory.controller;

import com.rahma.common.security.CurrentUser;
import com.rahma.inventory.dto.request.CreateWarehouseRequest;
import com.rahma.inventory.dto.response.WarehouseResponse;
import com.rahma.inventory.service.WarehouseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/warehouses")
public class WarehouseController {

    private final WarehouseService service;

    public WarehouseController(WarehouseService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<WarehouseResponse> create(CurrentUser user,
                                                     @Valid @RequestBody CreateWarehouseRequest req) {
        if (user == null || !user.isAdmin()) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req, user.orgId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WarehouseResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(service.get(id));
    }

    @GetMapping
    public ResponseEntity<List<WarehouseResponse>> listActive() {
        return ResponseEntity.ok(service.listActive());
    }

    @GetMapping("/mine")
    public ResponseEntity<List<WarehouseResponse>> listMine(CurrentUser user) {
        if (user == null || user.orgId() == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.ok(service.listByOrganization(user.orgId()));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<WarehouseResponse>> nearby(@RequestParam double lat,
                                                           @RequestParam double lng,
                                                           @RequestParam(defaultValue = "10") int radiusKm) {
        return ResponseEntity.ok(service.findNearby(lat, lng, radiusKm));
    }

    @PatchMapping("/{id}/active")
    public ResponseEntity<WarehouseResponse> setActive(CurrentUser user,
                                                        @PathVariable UUID id,
                                                        @RequestParam boolean active) {
        if (user == null || !user.isAdmin()) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.ok(service.setActive(id, active));
    }
}