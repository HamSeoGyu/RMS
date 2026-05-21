package com.robot4.rms.center.dto;

public record CenterSearchRequest(
        Integer rentalCompanyId,
        String centerTypeCd,
        String headquartersYn,
        String activeYn,
        String centerName,
        String searchKeyword
) {}