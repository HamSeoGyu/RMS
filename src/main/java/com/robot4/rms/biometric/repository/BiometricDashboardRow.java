package com.robot4.rms.biometric.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface BiometricDashboardRow {

    Integer getCenterId();

    String getCenterName();

    Integer getDeviceId();

    String getDeviceNo();

    Integer getModelId();

    String getModelName();

    Integer getModelVersionId();

    String getModelVersion();

    Integer getBatteryLevel();

    Integer getUserId();

    String getUserName();

    String getRecentUseDate();

    String getRecentUseTime();

    Integer getDailyUsageMins();

    BigDecimal getAvgRespRate();

    Integer getDailySteps();

    Long getTotalUsageMins();

    Long getTotalSteps();

    String getEmergencyTypeCd();

    String getEmergencyTypeName();

    LocalDateTime getEmergencyOccurredAt();

    LocalDateTime getLastReceivedAt();

    String getLocationAddress();

    BigDecimal getLatitude();

    BigDecimal getLongitude();
}