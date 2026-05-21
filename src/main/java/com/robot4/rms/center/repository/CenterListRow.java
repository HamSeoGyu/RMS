package com.robot4.rms.center.repository;

import java.time.LocalDateTime;

public interface CenterListRow {

    Integer getCenterId();

    String getCenterName();

    String getCenterTypeCd();

    String getActiveYn();

    Integer getPrimaryManagerId();

    String getPrimaryManagerName();

    String getPrimaryManagerPhone();

    String getAddress();

    String getAddressDetail();

    String getZipCode();

    String getCenterHeadName();

    String getRepresentativePhone();

    String getRepresentativeFax();

    LocalDateTime getCreatedAt();
}