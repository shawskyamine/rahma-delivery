package com.rahma.inventory.controller;

import com.rahma.common.enums.ItemCategory;
import com.rahma.common.security.CurrentUser;
import com.rahma.inventory.dto.request.CreateProductRequest;
import com.rahma.inventory.dto.response.ProductResponse;
import com.rahma.inventory.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(CurrentUser user,
                                                   @Valid @RequestBody CreateProductRequest req) {
        if (user == null || !user.isAdmin()) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(service.get(id));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> list(@RequestParam(required = false) ItemCategory category,
                                                       @RequestParam(required = false) String search) {
        if (search != null && !search.isBlank()) {
            return ResponseEntity.ok(service.search(search));
        }
        if (category != null) {
            return ResponseEntity.ok(service.listByCategory(category));
        }
        return ResponseEntity.ok(service.listAll());
    }

    @GetMapping("/essentials")
    public ResponseEntity<List<ProductResponse>> essentials() {
        return ResponseEntity.ok(service.listEssentials());
    }
}