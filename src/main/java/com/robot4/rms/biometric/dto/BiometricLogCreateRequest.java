package com.robot4.rms.biometric.dto;

import jakarta.validation.constraints.*;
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
public class BiometricLogCreateRequest {

        @NotNull(message = "디바이스 ID는 필수입니다.")
        private Integer deviceId;

        @NotNull(message = "임대 ID는 필수입니다.")
        private Long rentalId;

        @NotNull(message = "사용자 ID는 필수입니다.")
        private Integer userId;

        @NotNull(message = "로그 날짜는 필수입니다.")
        private LocalDate logDate;

        @NotNull(message = "일일 사용시간은 필수입니다.")
        @Min(value = 0, message = "일일 사용시간은 0 이상이어야 합니다.")
        private Integer dailyUsageMins;

        private BigDecimal avgRespRate;

        @NotNull(message = "일일 걸음수는 필수입니다.")
        @Min(value = 0, message = "일일 걸음수는 0 이상이어야 합니다.")
        private Integer dailySteps;

        private String remark;
}