package com.robot4.rms.rental.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface UserRentalStatusRow {

    Long getRentalId();

    Integer getUserId();

    String getUserName();

    String getUserPhone();

    Integer getDeviceId();

    String getDeviceNo();

    Integer getCenterId();

    String getCenterName();

    Integer getModelId();

    String getModelName();

    Integer getModelVersionId();

    String getModelVersion();

    String getRentalStatusCd();

    String getRentalStatusName();

    String getApprovalStatusCd();

    String getApprovalStatusName();

    LocalDateTime getRequestedAt();

    LocalDateTime getPlannedStartAt();

    LocalDateTime getReturnDueAt();

    LocalDateTime getReceivedAt();

    LocalDateTime getReturnedAt();

    String getRentalWearingYn();

    Integer getBatteryLevel();

    String getCurrentWearingYn();

    BigDecimal getRespRate();

    Integer getHeartRate();

    Integer getStepCount();

    BigDecimal getLatitude();

    BigDecimal getLongitude();

    String getLocationAddress();

    LocalDateTime getLastReceivedAt();
}