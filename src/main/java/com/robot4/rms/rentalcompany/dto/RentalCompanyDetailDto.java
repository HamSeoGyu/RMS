package com.robot4.rms.rentalcompany.dto;

import java.time.LocalDateTime;

public record RentalCompanyDetailDto(
        Integer rentalCompanyId,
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