package com.rahma.inventory.repository;

import com.rahma.inventory.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, UUID> {
    List<Warehouse> findByOrganizationId(UUID organizationId);
    List<Warehouse> findByActive(boolean active);
    List<Warehouse> findByActiveTrueAndCityIgnoreCase(String city);

    @Query(value = """
            SELECT w.* FROM warehouses w
            WHERE w.active = true
              AND (6371 * acos(
                    cos(radians(:lat)) * cos(radians(w.latitude)) *
                    cos(radians(w.longitude) - radians(:lng)) +
                    sin(radians(:lat)) * sin(radians(w.latitude))
                  )) <= :radiusKm
            ORDER BY (6371 * acos(
                    cos(radians(:lat)) * cos(radians(w.latitude)) *
                    cos(radians(w.longitude) - radians(:lng)) +
                    sin(radians(:lat)) * sin(radians(w.latitude))
                  ))
            """, nativeQuery = true)
    List<Warehouse> findNearby(@Param("lat") double lat,
                                @Param("lng") double lng,
                                @Param("radiusKm") int radiusKm);
}