package com.rahma.inventory.repository;

import com.rahma.inventory.entity.BasketTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BasketTemplateRepository extends JpaRepository<BasketTemplate, UUID> {
    List<BasketTemplate> findByOrganizationId(UUID organizationId);
    List<BasketTemplate> findByActive(boolean active);
    List<BasketTemplate> findByOrganizationIdAndActive(UUID organizationId, boolean active);
}