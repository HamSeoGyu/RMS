package com.robot4.rms.biometric.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor  // 추가
@AllArgsConstructor // 추가
public class BiometricStatusReceiveRequest {

        @NotNull(message = "디바이스 ID는 필수입니다.")
        private Integer deviceId;

        @NotNull(message = "임대 ID는 필수입니다.")
        private Long rentalId;

        @NotNull(message = "사용자 ID는 필수입니다.")
        private Integer userId;

        @Min(value = 0, message = "배터리는 0 이상이어야 합니다.")
        @Max(value = 100, message = "배터리는 100 이하이어야 합니다.")
        private Integer batteryLevel;

        @Size(max = 1)
        private String wearingYn;

        private BigDecimal respRate;

        @Min(value = 0, message = "심박수는 0 이상이어야 합니다.")
        private Integer heartRate;

        @Min(value = 0, message = "걸음수는 0 이상이어야 합니다.")
        private Integer stepCount;

        private BigDecimal latitude;
        private BigDecimal longitude;
        private String locationAddress;
        private LocalDateTime lastReceivedAt;
}