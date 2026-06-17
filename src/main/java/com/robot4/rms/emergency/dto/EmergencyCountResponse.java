package com.robot4.rms.emergency.dto;

import com.robot4.rms.emergency.repository.EmergencyCountRow;

public record EmergencyCountResponse(
        long totalCount,
        long todayCount,
        long recentCount,
        long highSeverityCount,
        long pendingActionCount,
        long completedActionCount
) {
    public static EmergencyCountResponse from(EmergencyCountRow row) {
        return new EmergencyCountResponse(
                safe(row.getTotalCount()),
                safe(row.getTodayCount()),
                safe(row.getRecentCount()),
                safe(row.getHighSeverityCount()),
                safe(row.getPendingActionCount()),
                safe(row.getCompletedActionCount())
        );
    }

    private static long safe(Long v) { return v == null ? 0L : v; }
}