package com.rahma.inventory.controller;

import com.rahma.common.security.CurrentUser;
import com.rahma.inventory.dto.request.CreateBasketTemplateRequest;
import com.rahma.inventory.dto.response.BasketTemplateResponse;
import com.rahma.inventory.service.BasketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/basket-templates")
public class BasketTemplateController {

    private final BasketService service;

    public BasketTemplateController(BasketService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<BasketTemplateResponse> create(CurrentUser user,
                                                          @Valid @RequestBody CreateBasketTemplateRequest req) {
        if (user == null || !user.isAdmin()) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createTemplate(req, user.orgId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BasketTemplateResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getTemplate(id));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<BasketTemplateResponse>> listMine(CurrentUser user) {
        if (user == null || user.orgId() == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.ok(service.listByOrganization(user.orgId()));
    }
}