package com.robot4.rms.device.dto;

public record DeviceStatusCountResponse(
        String deviceStatusCd,
        String deviceStatusName,
        long deviceCount
) {
}