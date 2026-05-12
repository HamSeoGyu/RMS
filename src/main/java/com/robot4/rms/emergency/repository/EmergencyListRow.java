package com.robot4.rms.emergency.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface EmergencyListRow {

    Long getEmergencyLogId();

    Integer getDeviceId();

    String getDeviceNo();

    Long getRentalId();

    Integer getCenterId();

    String getCenterName();

    Integer getModelId();

    String getModelName();

    Integer getUserId();

    String getUserName();

    String getEmergencyTypeCd();

    String getSeverityCd();

    String getActionStatusCd();

    Integer getRespRateAtEvent();

    String getActionContent();

    LocalDateTime getOccurredAt();

    String getRecentLocationAddress();

    BigDecimal getRecentLatitude();

    BigDecimal getRecentLongitude();

    LocalDateTime getLocationUpdatedAt();

    String getRemark();
}