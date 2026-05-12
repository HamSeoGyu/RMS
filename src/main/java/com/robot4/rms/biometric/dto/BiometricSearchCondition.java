package com.robot4.rms.biometric.dto;

public record BiometricSearchCondition(
        Integer modelId,
        Integer centerId,
        String wearingYn,
        String searchKeyword
) {
}