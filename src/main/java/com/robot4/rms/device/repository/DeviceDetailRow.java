package com.robot4.rms.device.repository;

import java.time.LocalDateTime;

public interface DeviceDetailRow {

    Integer getDeviceId();

    String getDeviceNo();

    Integer getCenterId();

    String getCenterName();

    Integer getModelId();

    String getModelName();

    Integer getModelVersionId();

    String getModelVersion();

    String getDeviceStatusCd();

    String getDeviceStatusName();

    String getRentalAvailabilityCd();

    String getRentalAvailabilityName();

    String getShipmentStatusCd();

    String getShipmentStatusName();

    Integer getBatteryLevel();

    LocalDateTime getWarehousedAt();

    LocalDateTime getSentToCenterAt();

    LocalDateTime getLastRentedAt();

    LocalDateTime getLastAsAt();

    LocalDateTime getReplacedAt();

    String getReplacementReason();

    LocalDateTime getDisposedAt();

    String getDisposalReasonCd();

    String getDisposalReasonDetail();

    LocalDateTime getStatusUpdatedAt();

    String getRemark();

    LocalDateTime getCreatedAt();

    LocalDateTime getUpdatedAt();
}