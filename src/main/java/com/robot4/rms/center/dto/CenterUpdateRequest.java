package com.robot4.rms.center.dto;

public record CenterUpdateRequest(
        String centerName,
        String centerTypeCd,
        String headquartersYn,
        String representativePhone,
        String address,
        String addressDetail,
        String zipCode,
        String remark
) {}
