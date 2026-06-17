package com.robot4.rms.biometric.dto;

import com.robot4.rms.biometric.repository.BiometricDashboardRow;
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
    public static BiometricDashboardResponse from(BiometricDashboardRow row) {
        return new BiometricDashboardResponse(
                row.getCenterId(),
                row.getCenterName(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getBatteryLevel(),
                row.getUserId(),
                row.getUserName(),
                row.getRecentUseDate(),
                row.getRecentUseTime(),
                row.getDailyUsageMins(),
                row.getAvgRespRate(),
                row.getDailySteps(),
                row.getTotalUsageMins(),
                row.getTotalSteps(),
                row.getEmergencyTypeCd(),
                row.getEmergencyTypeName(),
                row.getEmergencyOccurredAt(),
                row.getLastReceivedAt(),
                row.getLocationAddress(),
                row.getLatitude(),
                row.getLongitude()
        );
    }
}