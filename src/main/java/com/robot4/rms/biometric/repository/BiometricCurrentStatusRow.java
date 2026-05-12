package com.robot4.rms.biometric.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface BiometricCurrentStatusRow {

    Integer getCenterId();

    String getCenterName();

    Integer getDeviceId();

    String getDeviceNo();

    Integer getModelId();

    String getModelName();

    Integer getModelVersionId();

    String getModelVersion();

    Long getRentalId();

    Integer getUserId();

    String getUserName();

    Integer getBatteryLevel();

    String getWearingYn();

    BigDecimal getRespRate();

    Integer getHeartRate();

    Integer getStepCount();

    BigDecimal getLatitude();

    BigDecimal getLongitude();

    String getLocationAddress();

    LocalDateTime getLastReceivedAt();

    LocalDateTime getCreatedAt();

    LocalDateTime getUpdatedAt();
}