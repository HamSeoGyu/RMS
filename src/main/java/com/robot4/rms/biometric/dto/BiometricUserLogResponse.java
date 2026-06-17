package com.robot4.rms.biometric.dto;

import com.robot4.rms.biometric.repository.BiometricUserLogRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BiometricUserLogResponse(
        Long logId,

        Integer userId,
        String userName,

        Integer deviceId,
        String deviceNo,

        Long rentalId,

        Integer centerId,
        String centerName,

        Integer modelId,
        String modelName,

        Integer modelVersionId,
        String modelVersion,

        LocalDate logDate,

        Integer dailyUsageMins,
        BigDecimal avgRespRate,
        Integer dailySteps,

        String remark,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static BiometricUserLogResponse from(BiometricUserLogRow row) {
        return new BiometricUserLogResponse(
                row.getLogId(),
                row.getUserId(),
                row.getUserName(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getRentalId(),
                row.getCenterId(),
                row.getCenterName(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getLogDate(),
                row.getDailyUsageMins(),
                row.getAvgRespRate(),
                row.getDailySteps(),
                row.getRemark(),
                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }
}