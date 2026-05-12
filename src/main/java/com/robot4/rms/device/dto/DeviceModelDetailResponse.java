package com.robot4.rms.device.dto;

import java.util.List;

public record DeviceModelDetailResponse(
        Integer modelId,
        String modelName,
        String manufacturerName,
        String deviceTypeCd,
        long totalDeviceCount,
        List<DeviceModelVersionItemResponse> versions
) {
}