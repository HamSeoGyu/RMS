package com.robot4.rms.rental.dto;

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
}