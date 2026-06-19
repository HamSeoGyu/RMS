package com.robot4.rms.asrequest.dto;

import com.robot4.rms.asrequest.repository.AsRequestRow;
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
    public static AsRequestDetailResponse from(AsRequestRow row) {
        return new AsRequestDetailResponse(
                row.getAsId(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getSentToCenterAt(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getUserId(),
                row.getUserName(),
                row.getCenterId(),
                row.getCenterName(),
                row.getCheckManagerId(),
                row.getCheckManagerNameSnapshot(),
                row.getRepairManagerId(),
                row.getRepairManagerNameSnapshot(),
                row.getRequestTypeCd(),
                row.getRequestStatusCd(),
                row.getReceivedAt(),
                row.getCheckedAt(),
                row.getPickedUpAt(),
                row.getCompletedAt(),
                row.getSentToManagementCompanyAt(),
                row.getReshippedAt(),
                row.getSymptom(),
                row.getRequestDetail(),
                row.getProcessResultDetail(),
                row.getRemark(),
                row.getActiveYn(),
                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }
}