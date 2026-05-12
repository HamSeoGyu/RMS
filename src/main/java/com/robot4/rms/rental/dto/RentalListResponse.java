package com.robot4.rms.rental.dto;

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
}