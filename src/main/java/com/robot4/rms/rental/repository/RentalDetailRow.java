package com.robot4.rms.rental.repository;

import java.time.LocalDateTime;

public interface RentalDetailRow {

    Long getRentalId();

    String getRentalStatusCd();

    String getRentalStatusName();

    String getApprovalStatusCd();

    String getApprovalStatusName();

    Integer getCenterId();

    String getCenterName();

    Integer getUserId();

    String getUserName();

    String getUserPhone();

    Integer getDeviceId();

    String getDeviceNo();

    Integer getModelId();

    String getModelName();

    Integer getModelVersionId();

    String getModelVersion();

    Integer getBatteryLevel();

    LocalDateTime getRequestedAt();

    LocalDateTime getPlannedStartAt();

    LocalDateTime getReturnDueAt();

    LocalDateTime getReceivedAt();

    LocalDateTime getReturnedAt();

    String getWearingYn();

    Integer getRequestManagerId();

    String getRequestManagerNameSnapshot();

    Integer getApprovalManagerId();

    String getApprovalManagerNameSnapshot();

    String getRemark();

    LocalDateTime getCreatedAt();

    LocalDateTime getUpdatedAt();
}