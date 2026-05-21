package com.robot4.rms.asrequest.repository;

import java.time.LocalDateTime;

public interface AsRequestRow {

    Long getAsId();

    Integer getDeviceId();

    String getDeviceNo();

    LocalDateTime getSentToCenterAt();

    Integer getModelId();

    String getModelName();

    Integer getModelVersionId();

    String getModelVersion();

    Integer getUserId();

    String getUserName();

    Integer getCenterId();

    String getCenterName();

    Integer getCheckManagerId();

    String getCheckManagerNameSnapshot();

    Integer getRepairManagerId();

    String getRepairManagerNameSnapshot();

    String getRequestTypeCd();

    String getRequestStatusCd();

    LocalDateTime getReceivedAt();

    LocalDateTime getCheckedAt();

    LocalDateTime getPickedUpAt();

    LocalDateTime getCompletedAt();

    LocalDateTime getSentToManagementCompanyAt();

    LocalDateTime getReshippedAt();

    String getSymptom();

    String getRequestDetail();

    String getProcessResultDetail();

    String getRemark();

    String getActiveYn();

    LocalDateTime getCreatedAt();

    LocalDateTime getUpdatedAt();
}