package com.robot4.rms.emergency.dto;

import com.robot4.rms.emergency.repository.EmergencyListRow;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EmergencyListResponse(
        Long emergencyLogId,

        Integer deviceId,
        String deviceNo,

        Long rentalId,

        Integer centerId,
        String centerName,

        Integer modelId,
        String modelName,

        Integer userId,
        String userName,

        String emergencyTypeCd,
        String severityCd,
        String actionStatusCd,

        Integer respRateAtEvent,
        String actionContent,

        LocalDateTime occurredAt,

        String recentLocationAddress,
        BigDecimal recentLatitude,
        BigDecimal recentLongitude,
        LocalDateTime locationUpdatedAt,

        String remark
) {
    public static EmergencyListResponse from(EmergencyListRow row) {
        return new EmergencyListResponse(
                row.getEmergencyLogId(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getRentalId(),
                row.getCenterId(),
                row.getCenterName(),
                row.getModelId(),
                row.getModelName(),
                row.getUserId(),
                row.getUserName(),
                row.getEmergencyTypeCd(),
                row.getSeverityCd(),
                row.getActionStatusCd(),
                row.getRespRateAtEvent(),
                row.getActionContent(),
                row.getOccurredAt(),
                row.getRecentLocationAddress(),
                row.getRecentLatitude(),
                row.getRecentLongitude(),
                row.getLocationUpdatedAt(),
                row.getRemark()
        );
    }
}