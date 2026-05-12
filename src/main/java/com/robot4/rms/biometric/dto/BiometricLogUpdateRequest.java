package com.robot4.rms.biometric.dto;

import jakarta.validation.constraints.Min;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BiometricLogUpdateRequest(
        Integer deviceId,
        Long rentalId,
        Integer userId,
        LocalDate logDate,

        @Min(value = 0, message = "일일 사용시간은 0 이상이어야 합니다.")
        Integer dailyUsageMins,

        BigDecimal avgRespRate,

        @Min(value = 0, message = "일일 걸음수는 0 이상이어야 합니다.")
        Integer dailySteps,

        String remark
) {
}