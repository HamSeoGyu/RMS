package com.robot4.rms.device.dto;

import java.time.LocalDateTime;

public record DeviceModelVersionItemResponse(
        Integer modelVersionId,
        String modelVersion,
        String modelCode,
        Long manualFileId,
        LocalDateTime releasedAt,
        String specification,
        String remark
) {
}