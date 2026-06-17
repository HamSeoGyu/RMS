package com.robot4.rms.managementcompany.dto;

public record ManagementCompanyUpdateRequest(
        String companyName,
        String businessRegistrationNo,
        String representativePhone,
        String address,
        String addressDetail,
        String zipCode,
        String activeYn,
        String remark
) {}