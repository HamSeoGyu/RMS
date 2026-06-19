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
public class EmergencyLogUpdateRequest {

        private Integer deviceId;
        private Long rentalId;
        private Integer userId;
        private LocalDateTime occurredAt;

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