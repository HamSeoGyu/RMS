package com.robot4.rms.rental.repository;

import java.time.LocalDateTime;

public interface RentalListRow {

    Long getRentalId();

    String getRentalStatusCd();

    String getApprovalStatusCd();

    Integer getCenterId();

    String getCenterName();

    Integer getUserId();

    String getUserName();

    LocalDateTime getRequestedAt();

    LocalDateTime getPlannedStartAt();

    LocalDateTime getReturnDueAt();

    LocalDateTime getReceivedAt();

    String getWearingYn();

    Integer getDeviceId();

    String getDeviceNo();

    Integer getModelId();

    String getModelName();

    Integer getModelVersionId();

    String getModelVersion();

    Integer getBatteryLevel();

    LocalDateTime getReturnedAt();
}