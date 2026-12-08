package com.rahma.inventory.mapper;

import com.rahma.inventory.dto.response.BasketTemplateItemResponse;
import com.rahma.inventory.dto.response.BasketTemplateResponse;
import com.rahma.inventory.entity.BasketTemplate;
import com.rahma.inventory.entity.BasketTemplateItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BasketTemplateMapper {

    @Mapping(target = "items", ignore = true)
    BasketTemplateResponse toResponse(BasketTemplate template);

    BasketTemplateItemResponse toItemResponse(BasketTemplateItem item);

    default BasketTemplateResponse toResponseWithItems(BasketTemplate template, List<BasketTemplateItem> items) {
        return new BasketTemplateResponse(
                template.getId(),
                template.getOrganizationId(),
                template.getName(),
                template.getDescription(),
                template.getTargetHouseholdSize(),
                template.isActive(),
                items.stream().map(this::toItemResponse).toList()
        );
    }
}