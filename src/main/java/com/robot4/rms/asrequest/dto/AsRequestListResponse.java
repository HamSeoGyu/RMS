package com.robot4.rms.asrequest.dto;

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
}