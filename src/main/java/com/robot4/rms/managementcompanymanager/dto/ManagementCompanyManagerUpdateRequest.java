package com.robot4.rms.managementcompanymanager.dto;

public record ManagementCompanyManagerUpdateRequest(
        String managerName,
        String managerRole,
        String managerPhone,
        String managerEmail,
        Integer sortOrder,
        String activeYn,
        String remark
) {}