package com.robot4.rms.rental.dto;

import com.robot4.rms.rental.repository.RentalCenterCountRow;

public record RentalCenterCountResponse(
        Integer centerId,
        String centerName,
        long totalDeviceCount,
        long rentedDeviceCount,
        long availableDeviceCount
) {
    public static RentalCenterCountResponse from(RentalCenterCountRow row) {
        return new RentalCenterCountResponse(
                row.getCenterId(),
                row.getCenterName(),
                safe(row.getTotalDeviceCount()),
                safe(row.getRentedDeviceCount()),
                safe(row.getAvailableDeviceCount())
        );
    }

    private static long safe(Long v) { return v == null ? 0L : v; }
}