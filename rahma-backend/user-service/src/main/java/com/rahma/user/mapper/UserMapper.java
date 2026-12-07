package com.rahma.user.mapper;

import com.rahma.user.dto.response.UserResponse;
import com.rahma.user.dto.response.VolunteerProfileResponse;
import com.rahma.user.dto.response.DonorProfileResponse;
import com.rahma.user.entity.DonorProfile;
import com.rahma.user.entity.User;
import com.rahma.user.entity.VolunteerProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "volunteerProfile", ignore = true)
    @Mapping(target = "donorProfile", ignore = true)
    UserResponse toResponse(User user);

    VolunteerProfileResponse toResponse(VolunteerProfile profile);

    DonorProfileResponse toResponse(DonorProfile profile);
}