package com.robot4.rms.biometric.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface BiometricLogDetailRow {

    Long getLogId();

    Integer getDeviceId();

    String getDeviceNo();

    Long getRentalId();

    Integer getCenterId();

    String getCenterName();

    Integer getModelId();

    String getModelName();

    Integer getModelVersionId();

    String getModelVersion();

    Integer getUserId();

    String getUserName();

    String getUserPhone();

    LocalDate getLogDate();

    Integer getDailyUsageMins();

    BigDecimal getAvgRespRate();

    Integer getDailySteps();

    String getRemark();

    LocalDateTime getCreatedAt();

    LocalDateTime getUpdatedAt();
}