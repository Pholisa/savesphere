package com.savesphere.user.dto;

import java.time.OffsetDateTime;

public record UserProfileResponse(
        Long id,
        String fullName,
        String email,
        OffsetDateTime createdAt
) { }
