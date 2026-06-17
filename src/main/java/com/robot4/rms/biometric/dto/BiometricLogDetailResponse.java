package com.robot4.rms.biometric.dto;

import com.robot4.rms.biometric.repository.BiometricLogDetailRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BiometricLogDetailResponse(
        Long logId,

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

        LocalDate logDate,

        Integer dailyUsageMins,
        BigDecimal avgRespRate,
        Integer dailySteps,

        String remark,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static BiometricLogDetailResponse from(BiometricLogDetailRow row) {
        return new BiometricLogDetailResponse(
                row.getLogId(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getRentalId(),
                row.getCenterId(),
                row.getCenterName(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getUserId(),
                row.getUserName(),
                row.getUserPhone(),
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