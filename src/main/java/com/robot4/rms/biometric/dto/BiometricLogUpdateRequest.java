package com.robot4.rms.biometric.dto;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor  // 추가
@AllArgsConstructor // 추가
public class BiometricLogUpdateRequest {

        private Integer deviceId;
        private Long rentalId;
        private Integer userId;
        private LocalDate logDate;

        @Min(value = 0, message = "일일 사용시간은 0 이상이어야 합니다.")
        private Integer dailyUsageMins;

        private BigDecimal avgRespRate;

        @Min(value = 0, message = "일일 걸음수는 0 이상이어야 합니다.")
        private Integer dailySteps;

        private String remark;
}