package com.rahma.inventory.controller;

import com.rahma.common.security.CurrentUser;
import com.rahma.inventory.dto.request.AssembleBasketRequest;
import com.rahma.inventory.dto.response.AssembledBasketResponse;
import com.rahma.inventory.service.BasketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/basket-templates")
public class BasketAssemblyController {

    private final BasketService service;

    public BasketAssemblyController(BasketService service) {
        this.service = service;
    }

    @PostMapping("/{templateId}/assemble")
    public ResponseEntity<AssembledBasketResponse> assemble(CurrentUser user,
                                                             @PathVariable String templateId,
                                                             @Valid @RequestBody AssembleBasketRequest req) {
        if (user == null || !user.isAdmin()) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.assemble(req, user.userId()));
    }
}