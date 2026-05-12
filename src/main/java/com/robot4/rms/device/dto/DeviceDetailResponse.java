package com.robot4.rms.device.dto;

import java.time.LocalDateTime;

public record DeviceDetailResponse(
        Integer deviceId,
        String deviceNo,

        Integer centerId,
        String centerName,

        Integer modelId,
        String modelName,

        Integer modelVersionId,
        String modelVersion,

        String deviceStatusCd,
        String deviceStatusName,

        String rentalAvailabilityCd,
        String rentalAvailabilityName,

        String shipmentStatusCd,
        String shipmentStatusName,

        Integer batteryLevel,

        LocalDateTime warehousedAt,
        LocalDateTime sentToCenterAt,
        LocalDateTime lastRentedAt,
        LocalDateTime lastAsAt,

        LocalDateTime replacedAt,
        String replacementReason,

        LocalDateTime disposedAt,
        String disposalReasonCd,
        String disposalReasonDetail,

        LocalDateTime statusUpdatedAt,

        String remark,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}