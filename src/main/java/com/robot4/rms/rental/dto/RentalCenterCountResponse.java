package com.robot4.rms.rental.dto;

public record RentalCenterCountResponse(
        Integer centerId,
        String centerName,
        long totalDeviceCount,
        long rentedDeviceCount
) {
}