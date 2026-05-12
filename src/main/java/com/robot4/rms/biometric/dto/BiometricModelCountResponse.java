package com.robot4.rms.biometric.dto;

public record BiometricModelCountResponse(
        Integer modelId,
        String modelName,
        long totalDeviceCount,
        long usingDeviceCount
) {
}