package com.robot4.rms.center.dto;

import java.time.LocalDateTime;

public record CenterDetailResponse(
        Integer centerId,
        Integer rentalCompanyId,
        String centerName,
        String centerTypeCd,
        String headquartersYn,
        String representativePhone,
        String representativeFax,
        String centerHeadName,
        String address,
        String addressDetail,
        String zipCode,
        String remark,
        String activeYn,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}