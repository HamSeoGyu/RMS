package com.robot4.rms.biometric.dto;

import com.robot4.rms.biometric.repository.BiometricModelCountRow;

public record BiometricModelCountResponse(
        Integer modelId,
        String modelName,
        long totalDeviceCount,
        long usingDeviceCount
) {
    public static BiometricModelCountResponse from(BiometricModelCountRow row) {
        return new BiometricModelCountResponse(
                row.getModelId(),
                row.getModelName(),
                safe(row.getTotalDeviceCount()),
                safe(row.getUsingDeviceCount())
        );
    }

    private static long safe(Long v) { return v == null ? 0L : v; }
}