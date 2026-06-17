package com.robot4.rms.rentalcompany.dto;

public record RentalCompanyUpdateRequest(
        String companyName,
        String businessRegistrationNo,
        String representativePhone,
        String address,
        String addressDetail,
        String zipCode,
        String activeYn,
        String remark
) {}