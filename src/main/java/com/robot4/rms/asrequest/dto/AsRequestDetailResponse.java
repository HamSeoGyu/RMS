package com.robot4.rms.asrequest.dto;

import java.time.LocalDateTime;

public record AsRequestDetailResponse(
        Long asId,
        Integer deviceId,
        String deviceNo,
        LocalDateTime sentToCenterAt,
        Integer modelId,
        String modelName,
        Integer modelVersionId,
        String modelVersion,
        Integer userId,
        String userName,
        Integer centerId,
        String centerName,
        Integer checkManagerId,
        String checkManagerNameSnapshot,
        Integer repairManagerId,
        String repairManagerNameSnapshot,
        String requestTypeCd,
        String requestStatusCd,
        LocalDateTime receivedAt,
        LocalDateTime checkedAt,
        LocalDateTime pickedUpAt,
        LocalDateTime completedAt,
        LocalDateTime sentToManagementCompanyAt,
        LocalDateTime reshippedAt,
        String symptom,
        String requestDetail,
        String processResultDetail,
        String remark,
        String activeYn,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}