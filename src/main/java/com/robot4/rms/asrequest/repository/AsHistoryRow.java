package com.robot4.rms.asrequest.repository;

import java.time.LocalDateTime;

public interface AsHistoryRow {

    Long getAsId();

    Integer getDeviceId();

    String getDeviceNo();

    Integer getUserId();

    String getUserName();

    LocalDateTime getRentalReceivedAt();

    String getRequestStatusCd();

    String getRequestTypeCd();

    LocalDateTime getReceivedAt();

    String getRequestDetail();

    String getCheckManagerNameSnapshot();

    LocalDateTime getCheckedAt();

    String getProcessResultDetail();

    String getRepairManagerNameSnapshot();

    LocalDateTime getCompletedAt();

    String getSymptom();
}