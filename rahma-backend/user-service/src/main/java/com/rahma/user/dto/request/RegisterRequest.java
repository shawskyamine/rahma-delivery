package com.rahma.user.dto.request;

import com.rahma.common.enums.Language;
import com.rahma.common.enums.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(
        @Email(message = "email must be valid")
        String email,

        @NotBlank(message = "phoneNumber is required")
        @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "phoneNumber must be E.164 (e.g. +212600000001)")
        String phoneNumber,

        @NotBlank(message = "password is required")
        @Size(min = 8, max = 72, message = "password must be 8-72 chars")
        String password,

        @NotBlank(message = "fullName is required")
        @Size(min = 2, max = 255)
        String fullName,

        @NotNull(message = "role is required")
        Role role,

        Language preferredLanguage
) {}