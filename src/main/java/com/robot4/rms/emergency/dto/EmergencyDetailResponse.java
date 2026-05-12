package com.robot4.rms.emergency.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EmergencyDetailResponse(
        Long emergencyLogId,

        Integer deviceId,
        String deviceNo,

        Long rentalId,

        Integer centerId,
        String centerName,

        Integer modelId,
        String modelName,

        Integer modelVersionId,
        String modelVersion,

        Integer userId,
        String userName,
        String userPhone,

        String emergencyTypeCd,
        String emergencyTypeName,

        String severityCd,
        String severityName,

        String actionStatusCd,
        String actionStatusName,

        Integer respRateAtEvent,

        String actionContent,

        LocalDateTime occurredAt,

        String recentLocationAddress,
        BigDecimal recentLatitude,
        BigDecimal recentLongitude,
        LocalDateTime locationUpdatedAt,

        String remark,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}