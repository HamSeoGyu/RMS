package com.robot4.rms.device.dto;

import com.robot4.rms.device.repository.DeviceCountRow;

public record DeviceCountResponse(
        long totalCount,
        long unshippedCount,
        long shippedCount,
        long replacedCount,
        long disposedCount,
        long rentedCount,
        long rentalWaitingCount,
        long asReceivedCount,
        long asInProgressCount,
        long returnedCount
) {
    public static DeviceCountResponse from(DeviceCountRow row) {
        return new DeviceCountResponse(
                safe(row.getTotalCount()),
                safe(row.getUnshippedCount()),
                safe(row.getShippedCount()),
                safe(row.getReplacedCount()),
                safe(row.getDisposedCount()),
                safe(row.getRentedCount()),
                safe(row.getRentalWaitingCount()),
                safe(row.getAsReceivedCount()),
                safe(row.getAsInProgressCount()),
                safe(row.getReturnedCount())
        );
    }

    private static long safe(Long v) { return v == null ? 0L : v; }
}