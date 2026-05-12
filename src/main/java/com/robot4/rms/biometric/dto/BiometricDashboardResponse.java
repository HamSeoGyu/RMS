package com.robot4.rms.biometric.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BiometricDashboardResponse(
        Integer centerId,
        String centerName,

        Integer deviceId,
        String deviceNo,

        Integer modelId,
        String modelName,

        Integer modelVersionId,
        String modelVersion,

        Integer batteryLevel,

        Integer userId,
        String userName,

        String recentUseDate,
        String recentUseTime,

        Integer dailyUsageMins,
        BigDecimal avgRespRate,
        Integer dailySteps,

        Long totalUsageMins,
        Long totalSteps,

        String emergencyTypeCd,
        String emergencyTypeName,
        LocalDateTime emergencyOccurredAt,

        LocalDateTime lastReceivedAt,

        String locationAddress,
        BigDecimal latitude,
        BigDecimal longitude
) {
}