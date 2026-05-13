package com.robot4.rms.managementcompany.dto;

public record ManagementCompanySearchRequest(
        String activeYn,
        String searchKeyword
) {}