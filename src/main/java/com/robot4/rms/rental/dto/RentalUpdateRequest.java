package com.robot4.rms.rental.dto;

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
public class RentalUpdateRequest {

        private Integer deviceId;
        private Integer userId;
        private Integer centerId;
        private Integer requestManagerId;

        @Size(max = 50)
        private String requestManagerNameSnapshot;

        private Integer approvalManagerId;

        @Size(max = 50)
        private String approvalManagerNameSnapshot;

        private LocalDateTime plannedStartAt;
        private LocalDateTime returnDueAt;
        private LocalDateTime receivedAt;
        private LocalDateTime returnedAt;

        @Size(max = 1)
        private String wearingYn;

        @Size(max = 30)
        private String rentalStatusCd;

        @Size(max = 30)
        private String approvalStatusCd;

        private String remark;
}