package com.robot4.rms.auth.dto;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long accountId,
        String loginId,
        String accountName,
        String organizationTypeCd,
        Integer organizationId,
        String roleCd
) {
}