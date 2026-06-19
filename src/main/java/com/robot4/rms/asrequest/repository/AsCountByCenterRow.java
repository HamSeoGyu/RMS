package com.robot4.rms.asrequest.repository;

public interface AsCountByCenterRow {

    Integer getCenterId();

    String getCenterName();

    Long getDeviceCount();

    Long getAsTotalCount();

    Long getAsReceivedCount();

    Long getAsInProgressCount();
}