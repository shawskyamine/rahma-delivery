package com.rahma.user.dto.request;

import com.rahma.common.enums.Language;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(min = 2, max = 255)
        String fullName,

        @Email(message = "email must be valid")
        String email,

        Language preferredLanguage
) {}