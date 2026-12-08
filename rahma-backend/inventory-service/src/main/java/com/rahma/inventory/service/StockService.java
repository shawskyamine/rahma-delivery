package com.rahma.inventory.service;

import com.rahma.common.exception.BusinessException;
import com.rahma.inventory.dto.request.*;
import com.rahma.inventory.dto.response.StockItemResponse;
import com.rahma.inventory.dto.response.StockMovementResponse;
import com.rahma.inventory.dto.response.StockSummaryResponse;
import com.rahma.inventory.entity.StockItem;
import com.rahma.inventory.entity.StockMovement;
import com.rahma.inventory.enums.MovementType;
import com.rahma.inventory.enums.ReferenceType;
import com.rahma.inventory.mapper.StockItemMapper;
import com.rahma.inventory.repository.ProductRepository;
import com.rahma.inventory.repository.StockItemRepository;
import com.rahma.inventory.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class StockService {

    private final StockItemRepository stockItemRepository;
    private final StockMovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final StockItemMapper stockItemMapper;

    public StockService(StockItemRepository stockItemRepository,
                        StockMovementRepository movementRepository,
                        ProductRepository productRepository,
                        StockItemMapper stockItemMapper) {
        this.stockItemRepository = stockItemRepository;
        this.movementRepository = movementRepository;
        this.productRepository = productRepository;
        this.stockItemMapper = stockItemMapper;
    }

    // ---------- RECEIVE ----------

    @Transactional
    public StockItemResponse receive(ReceiveStockRequest req, UUID performedBy) {
        // Validate warehouse + product exist
        if (!productRepository.existsById(req.productId())) {
            throw new BusinessException("PRODUCT_NOT_FOUND", "Product not found", 404);
        }

        StockItem item = stockItemRepository
                .findByWarehouseIdAndProductIdAndBatchNumber(
                        req.warehouseId(), req.productId(), req.batchNumber())
                .orElseGet(() -> {
                    StockItem s = new StockItem();
                    s.setWarehouseId(req.warehouseId());
                    s.setProductId(req.productId());
                    s.setBatchNumber(req.batchNumber());
                    s.setExpiryDate(req.expiryDate());
                    s.setSourceDonationId(req.sourceDonationId());
                    s.setMinThreshold(req.minThreshold() == null ? BigDecimal.ZERO : req.minThreshold());
                    return s;
                });

        item.setQuantity(item.getQuantity().add(req.quantity()));
        StockItem saved = stockItemRepository.save(item);

        recordMovement(saved.getId(), MovementType.IN, req.quantity(),
                ReferenceType.DONATION, req.sourceDonationId(), performedBy, "Stock received");

        return stockItemMapper.toResponse(saved);
    }

    // ---------- ADJUST ----------

    @Transactional
    public StockItemResponse adjust(AdjustStockRequest req, UUID performedBy) {
        StockItem item = stockItemRepository.findByIdForUpdate(req.stockItemId())
                .orElseThrow(() -> new BusinessException("STOCK_ITEM_NOT_FOUND", "Stock item not found", 404));

        BigDecimal newQty = item.getQuantity().add(req.delta());
        if (newQty.signum() < 0) {
            throw new BusinessException("NEGATIVE_STOCK", "Adjustment would result in negative quantity", 400);
        }
        if (newQty.compareTo(item.getReservedQuantity()) < 0) {
            throw new BusinessException("BELOW_RESERVED", "Cannot reduce below reserved quantity", 400);
        }
        item.setQuantity(newQty);
        StockItem saved = stockItemRepository.save(item);

        recordMovement(saved.getId(), MovementType.ADJUSTMENT, req.delta(),
                ReferenceType.MANUAL, null, performedBy, req.reason());

        return stockItemMapper.toResponse(saved);
    }

    // ---------- RESERVE ----------

    @Transactional
    public List<StockItemResponse> reserve(ReserveStockRequest req) {
        List<StockItemResponse> results = new ArrayList<>();
        for (ReserveStockRequest.Item line : req.items()) {
            StockItem item = stockItemRepository.findByIdForUpdate(line.stockItemId())
                    .orElseThrow(() -> new BusinessException("STOCK_ITEM_NOT_FOUND",
                            "Stock item not found: " + line.stockItemId(), 404));

            if (!item.getWarehouseId().equals(req.warehouseId())) {
                throw new BusinessException("WAREHOUSE_MISMATCH",
                        "Stock item " + line.stockItemId() + " not in warehouse " + req.warehouseId(), 400);
            }

            BigDecimal available = item.getAvailableQuantity();
            if (available.compareTo(line.quantity()) < 0) {
                throw new BusinessException("INSUFFICIENT_STOCK",
                        "Insufficient stock for item " + line.stockItemId()
                                + " (available=" + available + ", requested=" + line.quantity() + ")", 409);
            }

            item.setReservedQuantity(item.getReservedQuantity().add(line.quantity()));
            StockItem saved = stockItemRepository.save(item);

            recordMovement(saved.getId(), MovementType.RESERVE, line.quantity(),
                    ReferenceType.MATCH, req.referenceId(), null, "Reserved for match");

            results.add(stockItemMapper.toResponse(saved));
        }
        return results;
    }

    // ---------- RELEASE ----------

    @Transactional
    public List<StockItemResponse> release(ReleaseStockRequest req) {
        List<StockItemResponse> results = new ArrayList<>();
        for (ReleaseStockRequest.Item line : req.items()) {
            StockItem item = stockItemRepository.findByIdForUpdate(line.stockItemId())
                    .orElseThrow(() -> new BusinessException("STOCK_ITEM_NOT_FOUND",
                            "Stock item not found: " + line.stockItemId(), 404));

            BigDecimal newReserved = item.getReservedQuantity().subtract(line.quantity());
            if (newReserved.signum() < 0) {
                throw new BusinessException("RELEASE_EXCEEDS_RESERVED",
                        "Cannot release more than reserved for item " + line.stockItemId(), 400);
            }
            item.setReservedQuantity(newReserved);
            StockItem saved = stockItemRepository.save(item);

            recordMovement(saved.getId(), MovementType.RELEASE, line.quantity(),
                    ReferenceType.MATCH, req.referenceId(), null, "Released reservation");

            results.add(stockItemMapper.toResponse(saved));
        }
        return results;
    }

    // ---------- COMMIT (reservation -> physical OUT) ----------

    @Transactional
    public List<StockItemResponse> commit(CommitStockRequest req) {
        List<StockItemResponse> results = new ArrayList<>();
        for (CommitStockRequest.Item line : req.items()) {
            StockItem item = stockItemRepository.findByIdForUpdate(line.stockItemId())
                    .orElseThrow(() -> new BusinessException("STOCK_ITEM_NOT_FOUND",
                            "Stock item not found: " + line.stockItemId(), 404));

            BigDecimal newReserved = item.getReservedQuantity().subtract(line.quantity());
            if (newReserved.signum() < 0) {
                throw new BusinessException("COMMIT_EXCEEDS_RESERVED",
                        "Cannot commit more than reserved for item " + line.stockItemId(), 400);
            }
            BigDecimal newQty = item.getQuantity().subtract(line.quantity());
            if (newQty.signum() < 0) {
                throw new BusinessException("COMMIT_EXCEEDS_STOCK",
                        "Commit would result in negative quantity for item " + line.stockItemId(), 409);
            }
            item.setReservedQuantity(newReserved);
            item.setQuantity(newQty);
            StockItem saved = stockItemRepository.save(item);

            recordMovement(saved.getId(), MovementType.OUT, line.quantity(),
                    ReferenceType.DELIVERY, req.referenceId(), null, "Committed on pickup");

            results.add(stockItemMapper.toResponse(saved));
        }
        return results;
    }

    // ---------- QUERIES ----------

    @Transactional(readOnly = true)
    public List<StockItemResponse> findByWarehouse(UUID warehouseId) {
        return stockItemRepository.findByWarehouseId(warehouseId).stream()
                .map(stockItemMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<StockItemResponse> findLow(UUID warehouseId) {
        List<StockItem> items = warehouseId == null
                ? stockItemRepository.findLowStock()
                : stockItemRepository.findLowStockByWarehouse(warehouseId);
        return items.stream().map(stockItemMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<StockItemResponse> findExpiring(int days) {
        return stockItemRepository.findExpiringBefore(LocalDate.now().plusDays(days)).stream()
                .map(stockItemMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<StockSummaryResponse> summary(UUID warehouseId) {
        return stockItemRepository.summaryByCategory(warehouseId).stream()
                .map(row -> new StockSummaryResponse(
                        (com.rahma.common.enums.ItemCategory) row[0],
                        (BigDecimal) row[1]))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> movements(UUID stockItemId) {
        return movementRepository.findByStockItemIdOrderByCreatedAtDesc(stockItemId).stream()
                .map(m -> new StockMovementResponse(
                        m.getId(), m.getStockItemId(), m.getType(), m.getQuantity(),
                        m.getReferenceType(), m.getReferenceId(), m.getPerformedBy(),
                        m.getReason(), m.getCreatedAt()))
                .toList();
    }

    // ---------- internal ----------

    private void recordMovement(UUID stockItemId, MovementType type, BigDecimal qty,
                                 ReferenceType refType, UUID refId, UUID performedBy, String reason) {
        StockMovement m = new StockMovement();
        m.setStockItemId(stockItemId);
        m.setType(type);
        m.setQuantity(qty);
        m.setReferenceType(refType);
        m.setReferenceId(refId);
        m.setPerformedBy(performedBy);
        m.setReason(reason);
        movementRepository.save(m);
    }
}