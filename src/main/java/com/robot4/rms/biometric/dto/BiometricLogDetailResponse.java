package com.robot4.rms.biometric.dto;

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
}