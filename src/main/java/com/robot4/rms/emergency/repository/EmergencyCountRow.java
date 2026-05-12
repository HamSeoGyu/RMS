package com.robot4.rms.emergency.repository;

public interface EmergencyCountRow {

    Long getTotalCount();

    Long getTodayCount();

    Long getRecentCount();

    Long getHighSeverityCount();

    Long getPendingActionCount();

    Long getCompletedActionCount();
}