package com.robot4.rms.emergency.dto;

import com.robot4.rms.emergency.repository.EmergencyUserLogRow;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EmergencyUserLogResponse(
        Long emergencyLogId,

        Integer userId,
        String userName,
        String userPhone,

        Integer deviceId,
        String deviceNo,

        Long rentalId,

        Integer centerId,
        String centerName,

        Integer modelId,
        String modelName,

        Integer modelVersionId,
        String modelVersion,

        String emergencyTypeCd,
        String emergencyTypeName,

        String severityCd,
        String severityName,

        String actionStatusCd,
        String actionStatusName,

        Integer respRateAtEvent,
        String actionContent,

        LocalDateTime occurredAt,

        String recentLocationAddress,
        BigDecimal recentLatitude,
        BigDecimal recentLongitude,
        LocalDateTime locationUpdatedAt,

        String remark,

        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static EmergencyUserLogResponse from(EmergencyUserLogRow row) {
        return new EmergencyUserLogResponse(
                row.getEmergencyLogId(),
                row.getUserId(),
                row.getUserName(),
                row.getUserPhone(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getRentalId(),
                row.getCenterId(),
                row.getCenterName(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getEmergencyTypeCd(),
                row.getEmergencyTypeName(),
                row.getSeverityCd(),
                row.getSeverityName(),
                row.getActionStatusCd(),
                row.getActionStatusName(),
                row.getRespRateAtEvent(),
                row.getActionContent(),
                row.getOccurredAt(),
                row.getRecentLocationAddress(),
                row.getRecentLatitude(),
                row.getRecentLongitude(),
                row.getLocationUpdatedAt(),
                row.getRemark(),
                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }
}