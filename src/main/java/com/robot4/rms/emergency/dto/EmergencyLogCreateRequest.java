package com.robot4.rms.emergency.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record EmergencyLogCreateRequest(

        @NotNull(message = "디바이스 ID는 필수입니다.")
        Integer deviceId,

        @NotNull(message = "임대 ID는 필수입니다.")
        Long rentalId,

        @NotNull(message = "사용자 ID는 필수입니다.")
        Integer userId,

        @NotNull(message = "응급 발생 시간은 필수입니다.")
        LocalDateTime occurredAt,

        @NotBlank(message = "응급 유형 코드는 필수입니다.")
        @Size(max = 30)
        String emergencyTypeCd,

        @Size(max = 30)
        String severityCd,

        @Size(max = 30)
        String actionStatusCd,

        @Min(value = 0, message = "응급 발생 당시 호흡수는 0 이상이어야 합니다.")
        Integer respRateAtEvent,

        String actionContent,

        String remark
) {
}