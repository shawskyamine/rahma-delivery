package com.rahma.inventory.controller;

import com.rahma.common.security.CurrentUser;
import com.rahma.inventory.dto.request.*;
import com.rahma.inventory.dto.response.StockItemResponse;
import com.rahma.inventory.dto.response.StockMovementResponse;
import com.rahma.inventory.dto.response.StockSummaryResponse;
import com.rahma.inventory.service.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stock")
public class StockController {

    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    @PostMapping("/receive")
    public ResponseEntity<StockItemResponse> receive(CurrentUser user,
                                                      @Valid @RequestBody ReceiveStockRequest req) {
        if (user == null || !user.isAdmin()) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.receive(req, user.userId()));
    }

    @PostMapping("/adjust")
    public ResponseEntity<StockItemResponse> adjust(CurrentUser user,
                                                     @Valid @RequestBody AdjustStockRequest req) {
        if (user == null || !user.isAdmin()) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.ok(service.adjust(req, user.userId()));
    }

    @PostMapping("/reserve")
    public ResponseEntity<List<StockItemResponse>> reserve(@Valid @RequestBody ReserveStockRequest req) {
        return ResponseEntity.ok(service.reserve(req));
    }

    @PostMapping("/release")
    public ResponseEntity<List<StockItemResponse>> release(@Valid @RequestBody ReleaseStockRequest req) {
        return ResponseEntity.ok(service.release(req));
    }

    @PostMapping("/commit")
    public ResponseEntity<List<StockItemResponse>> commit(@Valid @RequestBody CommitStockRequest req) {
        return ResponseEntity.ok(service.commit(req));
    }

    @GetMapping
    public ResponseEntity<List<StockItemResponse>> list(@RequestParam(required = false) UUID warehouseId) {
        if (warehouseId == null) return ResponseEntity.ok(List.of());
        return ResponseEntity.ok(service.findByWarehouse(warehouseId));
    }

    @GetMapping("/low")
    public ResponseEntity<List<StockItemResponse>> low(@RequestParam(required = false) UUID warehouseId) {
        return ResponseEntity.ok(service.findLow(warehouseId));
    }

    @GetMapping("/expiring")
    public ResponseEntity<List<StockItemResponse>> expiring(@RequestParam(defaultValue = "3") int days) {
        return ResponseEntity.ok(service.findExpiring(days));
    }

    @GetMapping("/summary")
    public ResponseEntity<List<StockSummaryResponse>> summary(@RequestParam(required = false) UUID warehouseId) {
        return ResponseEntity.ok(service.summary(warehouseId));
    }

    @GetMapping("/movements")
    public ResponseEntity<List<StockMovementResponse>> movements(@RequestParam UUID stockItemId) {
        return ResponseEntity.ok(service.movements(stockItemId));
    }
}