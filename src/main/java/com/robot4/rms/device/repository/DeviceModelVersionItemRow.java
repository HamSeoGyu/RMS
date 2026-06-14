package com.robot4.rms.device.repository;

import java.time.LocalDateTime;

public interface DeviceModelVersionItemRow {

    Integer getModelVersionId();

    String getModelVersion();

    String getModelCode();

    Long getManualFileId();

    String getManualFileName();

    LocalDateTime getReleasedAt();

    String getSpecification();

    String getRemark();
}
