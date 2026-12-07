package com.rahma.user.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Login accepts EITHER phoneNumber OR email (one must be present) + password.
 */
public record LoginRequest(
        String phoneNumber,
        String email,

        @NotBlank(message = "password is required")
        String password,

        String deviceInfo
) {}