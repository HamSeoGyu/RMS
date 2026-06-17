package com.robot4.rms.rental.dto;

import com.robot4.rms.rental.repository.RentalHistoryRow;
import java.time.LocalDateTime;

public record RentalHistoryResponse(
        Long rentalId,
        String rentalStatusCd,
        String approvalStatusCd,
        Integer centerId,
        String centerName,
        Integer userId,
        String userName,
        LocalDateTime plannedStartAt,
        LocalDateTime returnDueAt,
        LocalDateTime receivedAt,
        String wearingYn,
        Integer deviceId,
        String deviceNo,
        Integer modelId,
        String modelName,
        Integer batteryLevel,
        LocalDateTime returnedAt
) {
    public static RentalHistoryResponse from(RentalHistoryRow row) {
        return new RentalHistoryResponse(
                row.getRentalId(),
                row.getRentalStatusCd(),
                row.getApprovalStatusCd(),
                row.getCenterId(),
                row.getCenterName(),
                row.getUserId(),
                row.getUserName(),
                row.getPlannedStartAt(),
                row.getReturnDueAt(),
                row.getReceivedAt(),
                row.getWearingYn(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getModelId(),
                row.getModelName(),
                row.getBatteryLevel(),
                row.getReturnedAt()
        );
    }
}