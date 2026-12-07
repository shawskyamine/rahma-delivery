package com.rahma.user.dto.response;

import com.rahma.common.enums.Language;
import com.rahma.common.enums.Role;
import com.rahma.user.enums.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String phoneNumber,
        String fullName,
        Role role,
        UserStatus status,
        Language preferredLanguage,
        UUID organizationId,
        boolean phoneVerified,
        Instant lastLoginAt,
        Instant createdAt,
        VolunteerProfileResponse volunteerProfile,
        DonorProfileResponse donorProfile
) {}