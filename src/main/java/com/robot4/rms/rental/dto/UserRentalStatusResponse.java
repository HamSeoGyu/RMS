package com.robot4.rms.rental.dto;

import com.robot4.rms.rental.repository.UserRentalStatusRow;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UserRentalStatusResponse(
        Long rentalId,

        Integer userId,
        String userName,
        String userPhone,

        Integer deviceId,
        String deviceNo,

        Integer centerId,
        String centerName,

        Integer modelId,
        String modelName,

        Integer modelVersionId,
        String modelVersion,

        String rentalStatusCd,
        String rentalStatusName,

        String approvalStatusCd,
        String approvalStatusName,

        LocalDateTime requestedAt,
        LocalDateTime plannedStartAt,
        LocalDateTime returnDueAt,
        LocalDateTime receivedAt,
        LocalDateTime returnedAt,

        String rentalWearingYn,

        Integer batteryLevel,
        String currentWearingYn,

        BigDecimal respRate,
        Integer heartRate,
        Integer stepCount,

        BigDecimal latitude,
        BigDecimal longitude,
        String locationAddress,
        LocalDateTime lastReceivedAt
) {
    public static UserRentalStatusResponse from(UserRentalStatusRow row) {
        return new UserRentalStatusResponse(
                row.getRentalId(),
                row.getUserId(),
                row.getUserName(),
                row.getUserPhone(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getCenterId(),
                row.getCenterName(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getRentalStatusCd(),
                row.getRentalStatusName(),
                row.getApprovalStatusCd(),
                row.getApprovalStatusName(),
                row.getRequestedAt(),
                row.getPlannedStartAt(),
                row.getReturnDueAt(),
                row.getReceivedAt(),
                row.getReturnedAt(),
                row.getRentalWearingYn(),
                row.getBatteryLevel(),
                row.getCurrentWearingYn(),
                row.getRespRate(),
                row.getHeartRate(),
                row.getStepCount(),
                row.getLatitude(),
                row.getLongitude(),
                row.getLocationAddress(),
                row.getLastReceivedAt()
        );
    }
}