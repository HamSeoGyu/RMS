package com.robot4.rms.emergency.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record EmergencyLogUpdateRequest(
        Integer deviceId,
        Long rentalId,
        Integer userId,

        LocalDateTime occurredAt,

        @Size(max = 30)
        String emergencyTypeCd,

        @Size(max = 30)
        String severityCd,

        @Size(max = 30)
        String actionStatusCd,

        @Min(value = 0, message = "응급 발생 당시 호흡수는 0 이상이어야 합니다.")
        Integer respRateAtEvent,

        String actionContent,

        String remark
) {
}