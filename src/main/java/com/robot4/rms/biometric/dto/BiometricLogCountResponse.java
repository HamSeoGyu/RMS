package com.robot4.rms.biometric.dto;

import com.robot4.rms.biometric.repository.BiometricLogCountRow;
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
    public static BiometricLogCountResponse from(BiometricLogCountRow row) {
        return new BiometricLogCountResponse(
                safe(row.getTotalLogCount()),
                safe(row.getTodayLogCount()),
                safe(row.getUserCount()),
                safe(row.getDeviceCount()),
                safe(row.getTotalUsageMins()),
                row.getAvgRespRate() == null ? BigDecimal.ZERO : row.getAvgRespRate(),
                safe(row.getTotalSteps())
        );
    }

    private static long safe(Long v) { return v == null ? 0L : v; }
}