package com.robot4.rms.rental.dto;

import com.robot4.rms.rental.repository.RentalListRow;
import java.time.LocalDateTime;

public record RentalListResponse(
        Long rentalId,

        String rentalStatusCd,
        String approvalStatusCd,

        Integer centerId,
        String centerName,

        Integer userId,
        String userName,

        LocalDateTime requestedAt,

        LocalDateTime plannedStartAt,
        LocalDateTime returnDueAt,
        LocalDateTime receivedAt,

        String wearingYn,

        Integer deviceId,
        String deviceNo,

        Integer modelId,
        String modelName,

        Integer modelVersionId,
        String modelVersion,

        Integer batteryLevel,

        LocalDateTime returnedAt
) {
    public static RentalListResponse from(RentalListRow row) {
        return new RentalListResponse(
                row.getRentalId(),
                row.getRentalStatusCd(),
                row.getApprovalStatusCd(),
                row.getCenterId(),
                row.getCenterName(),
                row.getUserId(),
                row.getUserName(),
                row.getRequestedAt(),
                row.getPlannedStartAt(),
                row.getReturnDueAt(),
                row.getReceivedAt(),
                row.getWearingYn(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getBatteryLevel(),
                row.getReturnedAt()
        );
    }
}