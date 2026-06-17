package com.robot4.rms.asrequest.dto;

import com.robot4.rms.asrequest.repository.AsRequestRow;
import java.time.LocalDateTime;

public record AsRequestListResponse(
        Long asId,
        Integer deviceId,
        String deviceNo,
        Integer userId,
        String userName,
        Integer centerId,
        String centerName,
        String requestTypeCd,
        String requestStatusCd,
        LocalDateTime receivedAt,
        LocalDateTime checkedAt,
        LocalDateTime completedAt,
        String symptom,
        String activeYn,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static AsRequestListResponse from(AsRequestRow row) {
        return new AsRequestListResponse(
                row.getAsId(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getUserId(),
                row.getUserName(),
                row.getCenterId(),
                row.getCenterName(),
                row.getRequestTypeCd(),
                row.getRequestStatusCd(),
                row.getReceivedAt(),
                row.getCheckedAt(),
                row.getCompletedAt(),
                row.getSymptom(),
                row.getActiveYn(),
                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }
}