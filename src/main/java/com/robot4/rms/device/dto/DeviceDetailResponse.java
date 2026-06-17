package com.robot4.rms.device.dto;

import com.robot4.rms.device.repository.DeviceDetailRow;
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
    public static DeviceDetailResponse from(DeviceDetailRow row) {
        return new DeviceDetailResponse(
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getCenterId(),
                row.getCenterName(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getDeviceStatusCd(),
                row.getDeviceStatusName(),
                row.getRentalAvailabilityCd(),
                row.getRentalAvailabilityName(),
                row.getShipmentStatusCd(),
                row.getShipmentStatusName(),
                row.getBatteryLevel(),
                row.getWarehousedAt(),
                row.getSentToCenterAt(),
                row.getLastRentedAt(),
                row.getLastAsAt(),
                row.getReplacedAt(),
                row.getReplacementReason(),
                row.getDisposedAt(),
                row.getDisposalReasonCd(),
                row.getDisposalReasonDetail(),
                row.getStatusUpdatedAt(),
                row.getRemark(),
                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }
}