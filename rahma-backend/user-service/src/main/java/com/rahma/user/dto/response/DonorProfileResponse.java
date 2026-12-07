package com.rahma.user.dto.response;

import com.rahma.user.enums.DonorType;

import java.util.UUID;

public record DonorProfileResponse(
        UUID userId,
        DonorType donorType,
        int totalDonationsCount,
        boolean anonymousByDefault
) {}