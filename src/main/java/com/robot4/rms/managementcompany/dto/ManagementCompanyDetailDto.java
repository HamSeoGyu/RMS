package com.robot4.rms.managementcompany.dto;

import java.time.LocalDateTime;

public record ManagementCompanyDetailDto(
        Integer managementCompanyId,
        String companyName,
        String businessRegistrationNo,
        String representativePhone,
        String address,
        String addressDetail,
        String zipCode,
        String remark,
        String activeYn,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}