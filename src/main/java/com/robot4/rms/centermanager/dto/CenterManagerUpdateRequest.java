package com.robot4.rms.centermanager.dto;

public record CenterManagerUpdateRequest(
        String managerName,
        String managerRole,
        String managerTypeCd,
        String managerPhone,
        String managerEmail,
        Integer sortOrder,
        String activeYn,
        String remark
) {}