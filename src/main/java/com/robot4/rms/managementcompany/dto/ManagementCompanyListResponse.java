package com.robot4.rms.managementcompany.dto;

import java.time.LocalDateTime;

public record ManagementCompanyListResponse(
        Integer managementCompanyId,
        String companyName,
        String businessRegistrationNo,
        String activeYn,
        LocalDateTime createdAt
) {}