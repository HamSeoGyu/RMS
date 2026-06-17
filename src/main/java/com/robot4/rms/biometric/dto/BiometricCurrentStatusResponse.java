package com.robot4.rms.biometric.dto;

import com.robot4.rms.biometric.repository.BiometricCurrentStatusRow;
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
    public static BiometricCurrentStatusResponse from(BiometricCurrentStatusRow row) {
        return new BiometricCurrentStatusResponse(
                row.getCenterId(),
                row.getCenterName(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getRentalId(),
                row.getUserId(),
                row.getUserName(),
                row.getBatteryLevel(),
                row.getWearingYn(),
                row.getRespRate(),
                row.getHeartRate(),
                row.getStepCount(),
                row.getLatitude(),
                row.getLongitude(),
                row.getLocationAddress(),
                row.getLastReceivedAt(),
                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }
}