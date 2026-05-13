package com.robot4.rms.device.dto;

import java.time.LocalDateTime;

public record DeviceModelListResponse(
        Integer modelId,
        String modelName,
        String manufacturerName,
        String deviceTypeCd,
        String activeYn,
        String remark,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}