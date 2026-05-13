package com.robot4.rms.managementcompany.dto;

public record ManagementCompanyCreateRequest(
        String companyName,
        String businessRegistrationNo,
        String representativePhone,
        String address,
        String addressDetail,
        String zipCode,
        String remark
) {}