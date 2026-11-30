package com.savesphere.user.dto;

import java.time.OffsetDateTime;

public record RegisterResponse (
        Long id,
        String fullName,
        String email,
        OffsetDateTime createdAt
){}
