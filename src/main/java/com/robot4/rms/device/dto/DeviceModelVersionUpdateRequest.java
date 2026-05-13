package com.robot4.rms.device.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record DeviceModelVersionUpdateRequest(
        Long manualFileId,

        @Size(max = 30, message = "모델 버전은 30자 이하이어야 합니다.")
        String modelVersion,

        @Size(max = 50, message = "모델 코드는 50자 이하이어야 합니다.")
        String modelCode,

        String specification,

        LocalDateTime releasedAt,

        @Size(max = 1, message = "activeYn은 Y 또는 N이어야 합니다.")
        String activeYn,

        String remark
) {
}