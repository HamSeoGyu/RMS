package com.robot4.rms.biometric.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface BiometricUserLogRow {

    Long getLogId();

    Integer getUserId();

    String getUserName();

    Integer getDeviceId();

    String getDeviceNo();

    Long getRentalId();

    Integer getCenterId();

    String getCenterName();

    Integer getModelId();

    String getModelName();

    Integer getModelVersionId();

    String getModelVersion();

    LocalDate getLogDate();

    Integer getDailyUsageMins();

    BigDecimal getAvgRespRate();

    Integer getDailySteps();

    String getRemark();

    LocalDateTime getCreatedAt();

    LocalDateTime getUpdatedAt();
}