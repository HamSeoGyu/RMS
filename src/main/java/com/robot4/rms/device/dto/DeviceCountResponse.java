package com.robot4.rms.device.dto;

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
}