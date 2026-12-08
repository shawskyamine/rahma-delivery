package com.rahma.inventory.repository;

import com.rahma.inventory.entity.AssembledBasket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AssembledBasketRepository extends JpaRepository<AssembledBasket, UUID> {
    List<AssembledBasket> findByWarehouseId(UUID warehouseId);
    List<AssembledBasket> findByTemplateId(UUID templateId);
}