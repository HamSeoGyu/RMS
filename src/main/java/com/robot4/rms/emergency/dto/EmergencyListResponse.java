package com.robot4.rms.emergency.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EmergencyListResponse(
        Long emergencyLogId,

        Integer deviceId,
        String deviceNo,

        Long rentalId,

        Integer centerId,
        String centerName,

        Integer modelId,
        String modelName,

        Integer userId,
        String userName,

        String emergencyTypeCd,
        String severityCd,
        String actionStatusCd,

        Integer respRateAtEvent,
        String actionContent,

        LocalDateTime occurredAt,

        String recentLocationAddress,
        BigDecimal recentLatitude,
        BigDecimal recentLongitude,
        LocalDateTime locationUpdatedAt,

        String remark
) {
}