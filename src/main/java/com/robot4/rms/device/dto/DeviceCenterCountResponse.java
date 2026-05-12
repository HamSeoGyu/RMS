package com.robot4.rms.device.dto;

public record DeviceCenterCountResponse(
        Integer centerId,
        String centerName,
        long deviceCount
) {
}
