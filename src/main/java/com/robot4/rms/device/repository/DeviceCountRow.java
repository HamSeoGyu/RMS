package com.robot4.rms.device.repository;

public interface DeviceCountRow {

    Long getTotalCount();

    Long getUnshippedCount();

    Long getShippedCount();

    Long getReplacedCount();

    Long getDisposedCount();

    Long getRentedCount();

    Long getRentalWaitingCount();

    Long getAsReceivedCount();

    Long getAsInProgressCount();

    Long getReturnedCount();
}