package com.robot4.rms.device.dto;

import com.robot4.rms.device.repository.DeviceStatusCountRow;

public record DeviceStatusCountResponse(
        String deviceStatusCd,
        String deviceStatusName,
        long deviceCount
) {
    public static DeviceStatusCountResponse from(DeviceStatusCountRow row) {
        return new DeviceStatusCountResponse(
                row.getDeviceStatusCd(),
                row.getDeviceStatusName(),
                row.getDeviceCount() == null ? 0L : row.getDeviceCount()
        );
    }
}