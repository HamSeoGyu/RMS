package com.robot4.rms.rental.dto;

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
}