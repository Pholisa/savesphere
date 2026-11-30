package com.savesphere.user.dto;

public record LoginResponse (
        String accessToken,
        String tokenType
){ }
