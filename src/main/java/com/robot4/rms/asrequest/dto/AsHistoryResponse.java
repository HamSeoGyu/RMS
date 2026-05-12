package com.robot4.rms.asrequest.dto;

import java.time.LocalDateTime;

public record AsHistoryResponse(
        Long asId,
        Integer deviceId,
        String deviceNo,
        Integer userId,
        String userName,
        LocalDateTime rentalReceivedAt,
        String requestStatusCd,
        String requestTypeCd,
        LocalDateTime receivedAt,
        String requestDetail,
        String checkManagerNameSnapshot,
        LocalDateTime checkedAt,
        String processResultDetail,
        String repairManagerNameSnapshot,
        LocalDateTime completedAt,
        String symptom
) {
}