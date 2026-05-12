package com.robot4.rms.biometric.dto;

import java.math.BigDecimal;

public record BiometricLogCountResponse(
        long totalLogCount,
        long todayLogCount,
        long userCount,
        long deviceCount,
        long totalUsageMins,
        BigDecimal avgRespRate,
        long totalSteps
) {
}