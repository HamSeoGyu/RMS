package com.robot4.rms.managementcompanymanager.dto;

public record ManagementCompanyManagerSearchRequest(
        Integer managementCompanyId,
        String activeYn,
        String searchKeyword
) {}