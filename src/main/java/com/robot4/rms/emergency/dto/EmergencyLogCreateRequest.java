package com.robot4.rms.emergency.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor  // 추가
@AllArgsConstructor // 추가
public class EmergencyLogCreateRequest {

        @NotNull(message = "디바이스 ID는 필수입니다.")
        private Integer deviceId;

        @NotNull(message = "임대 ID는 필수입니다.")
        private Long rentalId;

        @NotNull(message = "사용자 ID는 필수입니다.")
        private Integer userId;

        @NotNull(message = "응급 발생 시간은 필수입니다.")
        private LocalDateTime occurredAt;

        @NotBlank(message = "응급 유형 코드는 필수입니다.")
        @Size(max = 30)
        private String emergencyTypeCd;

        @Size(max = 30)
        private String severityCd;

        @Size(max = 30)
        private String actionStatusCd;

        @Min(value = 0, message = "응급 발생 당시 호흡수는 0 이상이어야 합니다.")
        private Integer respRateAtEvent;

        private String actionContent;

        private String remark;
}