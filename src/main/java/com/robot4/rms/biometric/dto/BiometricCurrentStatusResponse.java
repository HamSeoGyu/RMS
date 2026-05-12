package com.robot4.rms.biometric.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BiometricCurrentStatusResponse(
        Integer centerId,
        String centerName,

        Integer deviceId,
        String deviceNo,

        Integer modelId,
        String modelName,

        Integer modelVersionId,
        String modelVersion,

        Long rentalId,

        Integer userId,
        String userName,

        Integer batteryLevel,
        String wearingYn,

        BigDecimal respRate,
        Integer heartRate,
        Integer stepCount,

        BigDecimal latitude,
        BigDecimal longitude,
        String locationAddress,

        LocalDateTime lastReceivedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}