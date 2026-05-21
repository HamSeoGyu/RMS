package com.robot4.rms.centermanager.repository;

import java.time.LocalDateTime;

public interface CenterManagerListRow {

    Integer getManagerId();

    Integer getCenterId();

    String getCenterName();

    String getManagerName();

    String getManagerRole();

    String getManagerTypeCd();

    String getManagerPhone();

    String getManagerEmail();

    String getActiveYn();

    LocalDateTime getCreatedAt();
}