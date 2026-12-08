package com.rahma.inventory.repository;

import com.rahma.inventory.entity.StockItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StockItemRepository extends JpaRepository<StockItem, UUID> {

    List<StockItem> findByWarehouseId(UUID warehouseId);
    List<StockItem> findByProductId(UUID productId);
    Optional<StockItem> findByWarehouseIdAndProductIdAndBatchNumber(UUID warehouseId, UUID productId, String batchNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StockItem s WHERE s.id = :id")
    Optional<StockItem> findByIdForUpdate(@Param("id") UUID id);

    @Query("SELECT s FROM StockItem s WHERE s.quantity <= s.minThreshold")
    List<StockItem> findLowStock();

    @Query("SELECT s FROM StockItem s WHERE s.quantity <= s.minThreshold AND s.warehouseId = :warehouseId")
    List<StockItem> findLowStockByWarehouse(@Param("warehouseId") UUID warehouseId);

    @Query("SELECT s FROM StockItem s WHERE s.expiryDate IS NOT NULL AND s.expiryDate <= :cutoff")
    List<StockItem> findExpiringBefore(@Param("cutoff") LocalDate cutoff);

    @Query("""
            SELECT p.category, SUM(s.quantity)
            FROM StockItem s
            JOIN Product p ON p.id = s.productId
            WHERE (:warehouseId IS NULL OR s.warehouseId = :warehouseId)
            GROUP BY p.category
            """)
    List<Object[]> summaryByCategory(@Param("warehouseId") UUID warehouseId);
}