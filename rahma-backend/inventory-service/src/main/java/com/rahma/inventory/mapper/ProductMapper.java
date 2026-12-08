package com.rahma.inventory.mapper;

import com.rahma.inventory.dto.response.ProductResponse;
import com.rahma.inventory.entity.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    ProductResponse toResponse(Product product);
}