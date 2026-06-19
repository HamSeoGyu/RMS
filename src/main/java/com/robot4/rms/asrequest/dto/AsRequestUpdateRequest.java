package com.robot4.rms.asrequest.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor  // 추가
@AllArgsConstructor // 추가
public class AsRequestUpdateRequest {

        private Integer deviceId;
        private Integer userId;
        private Integer centerId;
        private Integer checkManagerId;

        @Size(max = 50, message = "점검 담당자명은 50자 이하이어야 합니다.")
        private String checkManagerNameSnapshot;

        private Integer repairManagerId;

        @Size(max = 50, message = "수리 담당자명은 50자 이하이어야 합니다.")
        private String repairManagerNameSnapshot;

        @Size(max = 30, message = "AS 요청 유형 코드는 30자 이하이어야 합니다.")
        private String requestTypeCd;

        @Size(max = 30, message = "AS 요청 상태 코드는 30자 이하이어야 합니다.")
        private String requestStatusCd;

        private LocalDateTime receivedAt;
        private LocalDateTime checkedAt;
        private LocalDateTime pickedUpAt;
        private LocalDateTime completedAt;
        private LocalDateTime sentToManagementCompanyAt;
        private LocalDateTime reshippedAt;

        @Size(max = 100, message = "증상은 100자 이하이어야 합니다.")
        private String symptom;

        private String requestDetail;
        private String processResultDetail;
        private String remark;
}