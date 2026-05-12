package com.robot4.rms.device.dto;

public record DeviceModelInfoResponse(
        Integer modelId,
        String modelName,
        String manufacturerName,
        String deviceTypeCd
) {
}