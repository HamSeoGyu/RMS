package com.robot4.rms.centermanager.dto;

public record CenterManagerSearchRequest(
        Integer centerId,
        String activeYn,
        String managerTypeCd,
        String searchKeyword
) {}