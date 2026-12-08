package com.rahma.inventory.repository;

import com.rahma.inventory.entity.BasketTemplateItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BasketTemplateItemRepository extends JpaRepository<BasketTemplateItem, UUID> {
    List<BasketTemplateItem> findByTemplateId(UUID templateId);
    void deleteByTemplateId(UUID templateId);
}