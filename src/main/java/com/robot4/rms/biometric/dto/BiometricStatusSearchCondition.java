package com.robot4.rms.biometric.dto;

public record BiometricStatusSearchCondition(
        Integer centerId,
        Integer modelId,
        Integer userId,
        String wearingYn,
        String searchKeyword
) {
}