package com.robot4.rms.managementcompanymanager.dto;

import java.time.LocalDateTime;

public record ManagementCompanyManagerDto(
        Integer managerId,
        Integer managementCompanyId,
        String managerName,
        String managerRole,
        String managerPhone,
        String activeYn,
        LocalDateTime createdAt
) {}