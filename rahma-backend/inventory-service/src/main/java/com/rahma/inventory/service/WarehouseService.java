package com.rahma.inventory.service;

import com.rahma.common.exception.BusinessException;
import com.rahma.inventory.dto.request.CreateWarehouseRequest;
import com.rahma.inventory.dto.response.WarehouseResponse;
import com.rahma.inventory.entity.Warehouse;
import com.rahma.inventory.mapper.WarehouseMapper;
import com.rahma.inventory.repository.WarehouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseMapper warehouseMapper;

    public WarehouseService(WarehouseRepository warehouseRepository, WarehouseMapper warehouseMapper) {
        this.warehouseRepository = warehouseRepository;
        this.warehouseMapper = warehouseMapper;
    }

    @Transactional
    public WarehouseResponse create(CreateWarehouseRequest req, UUID organizationId) {
        Warehouse w = new Warehouse();
        w.setOrganizationId(organizationId);
        w.setName(req.name());
        w.setAddress(req.address());
        w.setCity(req.city());
        w.setLatitude(req.latitude());
        w.setLongitude(req.longitude());
        w.setCapacityUnits(req.capacityUnits() == null ? 0 : req.capacityUnits());
        w.setManagerUserId(req.managerUserId());
        w.setActive(true);
        return warehouseMapper.toResponse(warehouseRepository.save(w));
    }

    @Transactional(readOnly = true)
    public WarehouseResponse get(UUID id) {
        return warehouseMapper.toResponse(warehouseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("WAREHOUSE_NOT_FOUND", "Warehouse not found", 404)));
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponse> listByOrganization(UUID organizationId) {
        return warehouseRepository.findByOrganizationId(organizationId).stream()
                .map(warehouseMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponse> listActive() {
        return warehouseRepository.findByActive(true).stream()
                .map(warehouseMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponse> findNearby(double lat, double lng, int radiusKm) {
        return warehouseRepository.findNearby(lat, lng, radiusKm).stream()
                .map(warehouseMapper::toResponse).toList();
    }

    @Transactional
    public WarehouseResponse setActive(UUID id, boolean active) {
        Warehouse w = warehouseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("WAREHOUSE_NOT_FOUND", "Warehouse not found", 404));
        w.setActive(active);
        return warehouseMapper.toResponse(warehouseRepository.save(w));
    }
}