package com.robot4.rms.global.security;

public record LoginAccount(
        Long accountId,
        String loginId,
        String accountName,
        String organizationTypeCd,
        Integer organizationId,
        String roleCd
) {
}