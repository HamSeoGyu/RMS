package com.robot4.rms.asrequest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AsRequestCreateRequest(

        @NotNull(message = "디바이스 ID는 필수입니다.")
        Integer deviceId,

        @NotNull(message = "사용자 ID는 필수입니다.")
        Integer userId,

        @NotNull(message = "센터 ID는 필수입니다.")
        Integer centerId,

        Integer checkManagerId,

        @Size(max = 50, message = "점검 담당자명은 50자 이하이어야 합니다.")
        String checkManagerNameSnapshot,

        Integer repairManagerId,

        @Size(max = 50, message = "수리 담당자명은 50자 이하이어야 합니다.")
        String repairManagerNameSnapshot,

        @Size(max = 30, message = "AS 요청 유형 코드는 30자 이하이어야 합니다.")
        String requestTypeCd,

        @Size(max = 30, message = "AS 요청 상태 코드는 30자 이하이어야 합니다.")
        String requestStatusCd,

        LocalDateTime receivedAt,
        LocalDateTime checkedAt,
        LocalDateTime pickedUpAt,
        LocalDateTime completedAt,
        LocalDateTime sentToManagementCompanyAt,
        LocalDateTime reshippedAt,

        @Size(max = 100, message = "증상은 100자 이하이어야 합니다.")
        String symptom,

        String requestDetail,
        String processResultDetail,
        String remark
) {
}