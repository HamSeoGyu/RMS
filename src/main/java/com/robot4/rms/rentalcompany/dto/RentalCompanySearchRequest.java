package com.robot4.rms.rentalcompany.dto;

public record RentalCompanySearchRequest(
        Integer managementCompanyId,
        String activeYn,
        String searchKeyword
) {}