package com.robot4.rms.center.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CenterSaveRequest(
        @NotNull Integer rentalCompanyId,
        @NotBlank String centerName,
        String centerTypeCd,
        String headquartersYn,
        String representativePhone,
        String representativeFax,
        String centerHeadName,
        String address,
        String addressDetail,
        String zipCode,
        String remark
) {}