package com.rahma.user.mapper;

import com.rahma.user.dto.response.OrganizationResponse;
import com.rahma.user.entity.Organization;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrganizationMapper {
    OrganizationResponse toResponse(Organization organization);
}