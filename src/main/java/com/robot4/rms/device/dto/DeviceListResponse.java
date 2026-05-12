package com.robot4.rms.device.dto;

import java.time.LocalDateTime;

public record DeviceListResponse(
        Integer deviceId,
        String deviceNo,

        Integer centerId,
        String centerName,

        Integer modelId,
        String modelName,

        String deviceStatusCd,
        String rentalAvailabilityCd,

        Integer batteryLevel,

        LocalDateTime lastRentedAt,
        LocalDateTime lastAsAt,
        LocalDateTime warehousedAt,

        String remark,

        LocalDateTime sentToCenterAt,
        String shipmentStatusCd,
        String shipmentStatusName,

        LocalDateTime replacedAt,
        String replacementReason,
        LocalDateTime statusUpdatedAt
) {
}