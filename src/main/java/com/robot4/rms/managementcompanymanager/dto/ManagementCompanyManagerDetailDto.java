package com.robot4.rms.managementcompanymanager.dto;

import java.time.LocalDateTime;

public record ManagementCompanyManagerDetailDto(
        Integer managerId,
        Integer managementCompanyId,
        String managerName,
        String managerRole,
        String managerPhone,
        String managerEmail,
        Integer sortOrder,
        String remark,
        String activeYn,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}