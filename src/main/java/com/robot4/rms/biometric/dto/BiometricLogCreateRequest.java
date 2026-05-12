package com.robot4.rms.biometric.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BiometricLogCreateRequest(

        @NotNull(message = "디바이스 ID는 필수입니다.")
        Integer deviceId,

        @NotNull(message = "임대 ID는 필수입니다.")
        Long rentalId,

        @NotNull(message = "사용자 ID는 필수입니다.")
        Integer userId,

        @NotNull(message = "로그 날짜는 필수입니다.")
        LocalDate logDate,

        @NotNull(message = "일일 사용시간은 필수입니다.")
        @Min(value = 0, message = "일일 사용시간은 0 이상이어야 합니다.")
        Integer dailyUsageMins,

        BigDecimal avgRespRate,

        @NotNull(message = "일일 걸음수는 필수입니다.")
        @Min(value = 0, message = "일일 걸음수는 0 이상이어야 합니다.")
        Integer dailySteps,

        String remark
) {
}