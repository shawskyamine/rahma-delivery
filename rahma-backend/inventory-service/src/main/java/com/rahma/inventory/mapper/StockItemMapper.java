package com.rahma.inventory.mapper;

import com.rahma.inventory.dto.response.StockItemResponse;
import com.rahma.inventory.entity.StockItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StockItemMapper {

    @Mapping(target = "availableQuantity", expression = "java(item.getAvailableQuantity())")
    StockItemResponse toResponse(StockItem item);
}