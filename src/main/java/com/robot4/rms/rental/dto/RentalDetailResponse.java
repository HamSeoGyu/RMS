package com.robot4.rms.rental.dto;

import com.robot4.rms.rental.repository.RentalDetailRow;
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
    public static RentalDetailResponse from(RentalDetailRow row) {
        return new RentalDetailResponse(
                row.getRentalId(),
                row.getRentalStatusCd(),
                row.getRentalStatusName(),
                row.getApprovalStatusCd(),
                row.getApprovalStatusName(),
                row.getCenterId(),
                row.getCenterName(),
                row.getUserId(),
                row.getUserName(),
                row.getUserPhone(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getBatteryLevel(),
                row.getRequestedAt(),
                row.getPlannedStartAt(),
                row.getReturnDueAt(),
                row.getReceivedAt(),
                row.getReturnedAt(),
                row.getWearingYn(),
                row.getRequestManagerId(),
                row.getRequestManagerNameSnapshot(),
                row.getApprovalManagerId(),
                row.getApprovalManagerNameSnapshot(),
                row.getRemark(),
                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }
}