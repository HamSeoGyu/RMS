package com.robot4.rms.device.dto;

import java.time.LocalDateTime;

public record DeviceModelVersionListResponse(
        Integer modelVersionId,
        Integer modelId,
        String modelName,
        Long manualFileId,
        String modelVersion,
        String modelCode,
        String specification,
        LocalDateTime releasedAt,
        String activeYn,
        String remark,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}