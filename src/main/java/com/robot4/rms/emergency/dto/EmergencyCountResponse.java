package com.robot4.rms.emergency.dto;

public record EmergencyCountResponse(
        long totalCount,
        long todayCount,
        long recentCount,
        long highSeverityCount,
        long pendingActionCount,
        long completedActionCount
) {
}