package com.robot4.rms.emergency.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface EmergencyUserLogRow {

    Long getEmergencyLogId();

    Integer getUserId();

    String getUserName();

    String getUserPhone();

    Integer getDeviceId();

    String getDeviceNo();

    Long getRentalId();

    Integer getCenterId();

    String getCenterName();

    Integer getModelId();

    String getModelName();

    Integer getModelVersionId();

    String getModelVersion();

    String getEmergencyTypeCd();

    String getEmergencyTypeName();

    String getSeverityCd();

    String getSeverityName();

    String getActionStatusCd();

    String getActionStatusName();

    Integer getRespRateAtEvent();

    String getActionContent();

    LocalDateTime getOccurredAt();

    String getRecentLocationAddress();

    BigDecimal getRecentLatitude();

    BigDecimal getRecentLongitude();

    LocalDateTime getLocationUpdatedAt();

    String getRemark();

    LocalDateTime getCreatedAt();

    LocalDateTime getUpdatedAt();
}