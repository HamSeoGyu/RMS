package com.robot4.rms.centermanager.dto;

public record CenterManagerCreateRequest(
        Integer centerId,
        String managerName,
        String managerRole,
        String managerTypeCd,
        String managerPhone,
        String managerEmail,
        Integer sortOrder,
        String remark
) {}