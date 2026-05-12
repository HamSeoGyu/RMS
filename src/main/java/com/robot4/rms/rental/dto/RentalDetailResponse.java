package com.robot4.rms.rental.dto;

import java.time.LocalDateTime;

public record RentalDetailResponse(
        Long rentalId,

        String rentalStatusCd,
        String rentalStatusName,

        String approvalStatusCd,
        String approvalStatusName,

        Integer centerId,
        String centerName,

        Integer userId,
        String userName,
        String userPhone,

        Integer deviceId,
        String deviceNo,

        Integer modelId,
        String modelName,

        Integer modelVersionId,
        String modelVersion,

        Integer batteryLevel,

        LocalDateTime requestedAt,
        LocalDateTime plannedStartAt,
        LocalDateTime returnDueAt,
        LocalDateTime receivedAt,
        LocalDateTime returnedAt,

        String wearingYn,

        Integer requestManagerId,
        String requestManagerNameSnapshot,

        Integer approvalManagerId,
        String approvalManagerNameSnapshot,

        String remark,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}