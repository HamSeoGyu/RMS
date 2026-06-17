package com.robot4.rms.asrequest.dto;

import com.robot4.rms.asrequest.repository.AsHistoryRow;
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
    public static AsHistoryResponse from(AsHistoryRow row) {
        return new AsHistoryResponse(
                row.getAsId(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getUserId(),
                row.getUserName(),
                row.getRentalReceivedAt(),
                row.getRequestStatusCd(),
                row.getRequestTypeCd(),
                row.getReceivedAt(),
                row.getRequestDetail(),
                row.getCheckManagerNameSnapshot(),
                row.getCheckedAt(),
                row.getProcessResultDetail(),
                row.getRepairManagerNameSnapshot(),
                row.getCompletedAt(),
                row.getSymptom()
        );
    }
}