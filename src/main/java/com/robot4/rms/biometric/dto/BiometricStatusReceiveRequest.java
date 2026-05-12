package com.robot4.rms.biometric.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BiometricStatusReceiveRequest(

        @NotNull(message = "디바이스 ID는 필수입니다.")
        Integer deviceId,

        @NotNull(message = "임대 ID는 필수입니다.")
        Long rentalId,

        @NotNull(message = "사용자 ID는 필수입니다.")
        Integer userId,

        @Min(value = 0, message = "배터리는 0 이상이어야 합니다.")
        @Max(value = 100, message = "배터리는 100 이하이어야 합니다.")
        Integer batteryLevel,

        @Size(max = 1)
        String wearingYn,

        BigDecimal respRate,

        @Min(value = 0, message = "심박수는 0 이상이어야 합니다.")
        Integer heartRate,

        @Min(value = 0, message = "걸음수는 0 이상이어야 합니다.")
        Integer stepCount,

        BigDecimal latitude,

        BigDecimal longitude,

        String locationAddress,

        LocalDateTime lastReceivedAt
) {
}