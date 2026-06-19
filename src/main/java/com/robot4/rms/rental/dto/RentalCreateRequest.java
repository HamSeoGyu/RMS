package com.robot4.rms.rental.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor  // 추가
@AllArgsConstructor // 추가
public class RentalCreateRequest {

        @NotNull(message = "디바이스 ID는 필수입니다.")
        private Integer deviceId;

        @NotNull(message = "사용자 ID는 필수입니다.")
        private Integer userId;

        @NotNull(message = "지점 ID는 필수입니다.")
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

        @NotBlank(message = "착용 여부는 필수입니다.")
        @Size(max = 1)
        private String wearingYn;

        @NotBlank(message = "임대 상태 코드는 필수입니다.")
        @Size(max = 30)
        private String rentalStatusCd;

        @Size(max = 30)
        private String approvalStatusCd;

        private String remark;
}