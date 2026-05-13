package com.robot4.rms.rentalcompany.dto;

import java.time.LocalDateTime;

public record RentalCompanyListResponse(
        Integer rentalCompanyId,
        Integer managementCompanyId,
        String companyName,
        String businessRegistrationNo,
        String activeYn,
        LocalDateTime createdAt
) {}