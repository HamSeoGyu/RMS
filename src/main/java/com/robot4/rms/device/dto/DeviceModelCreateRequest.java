package com.robot4.rms.device.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor  // 추가
@AllArgsConstructor // 추가
public class DeviceModelCreateRequest {

        @NotBlank(message = "모델명은 필수입니다.")
        @Size(max = 100, message = "모델명은 100자 이하이어야 합니다.")
        private String modelName;

        @Size(max = 100, message = "제조사명은 100자 이하이어야 합니다.")
        private String manufacturerName;

        @Size(max = 30, message = "디바이스 유형 코드는 30자 이하이어야 합니다.")
        private String deviceTypeCd;

        @Size(max = 1, message = "activeYn은 Y 또는 N이어야 합니다.")
        private String activeYn;

        private String remark;
}