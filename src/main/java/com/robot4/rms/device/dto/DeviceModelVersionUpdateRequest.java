package com.robot4.rms.device.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor  // 추가
@AllArgsConstructor // 추가
public class DeviceModelVersionUpdateRequest {

        private Long manualFileId;

        @Size(max = 30, message = "모델 버전은 30자 이하이어야 합니다.")
        private String modelVersion;

        @Size(max = 50, message = "모델 코드는 50자 이하이어야 합니다.")
        private String modelCode;

        private String specification;
        private LocalDateTime releasedAt;

        @Size(max = 1, message = "activeYn은 Y 또는 N이어야 합니다.")
        private String activeYn;

        private String remark;
}