package com.robot4.rms.device.dto;

public record DeviceSearchCondition(
        Integer centerId,
        Integer modelId,
        String deviceStatusCd,
        String rentalAvailabilityCd,
        String searchKeyword
) {
}
