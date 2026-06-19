package com.robot4.rms.asrequest.dto;

import com.robot4.rms.asrequest.repository.AsRequestRow;
import java.time.LocalDateTime;

/**
 * PDF 화면설계 4페이지 "디바이스 AS 관리" 그리드 컬럼 매핑.
 *
 * 그리드 컬럼: 선택, 순번, 이력(Draw), 상태, 지점발송일, 유형, 접수일, 접수자,
 *           확인자, 확인일, 수거일, 담당자, 완료일, 재발송일, 디바이스ID, 모델명, 상세(Draw)
 *
 * "접수자" = 신청자(app_user.user_name) 으로 매핑.
 */
public record AsRequestListResponse(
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
        String requestTypeCd,
        String requestStatusCd,
        LocalDateTime receivedAt,
        String checkManagerNameSnapshot,
        LocalDateTime checkedAt,
        LocalDateTime pickedUpAt,
        String repairManagerNameSnapshot,
        LocalDateTime completedAt,
        LocalDateTime reshippedAt,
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
                row.getSentToCenterAt(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getUserId(),
                row.getUserName(),
                row.getCenterId(),
                row.getCenterName(),
                row.getRequestTypeCd(),
                row.getRequestStatusCd(),
                row.getReceivedAt(),
                row.getCheckManagerNameSnapshot(),
                row.getCheckedAt(),
                row.getPickedUpAt(),
                row.getRepairManagerNameSnapshot(),
                row.getCompletedAt(),
                row.getReshippedAt(),
                row.getSymptom(),
                row.getActiveYn(),
                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }
}