package com.rahma.inventory.mapper;

import com.rahma.inventory.dto.response.WarehouseResponse;
import com.rahma.inventory.entity.Warehouse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WarehouseMapper {
    WarehouseResponse toResponse(Warehouse warehouse);
}