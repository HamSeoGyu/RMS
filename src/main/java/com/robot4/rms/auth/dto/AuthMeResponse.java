package com.robot4.rms.auth.dto;

public record AuthMeResponse(
        Long accountId,
        String loginId,
        String accountName,
        String organizationTypeCd,
        Integer organizationId,
        String roleCd
) {
}