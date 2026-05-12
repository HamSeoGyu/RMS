package com.robot4.rms.rental.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record RentalCreateRequest(

        @NotNull(message = "디바이스 ID는 필수입니다.")
        Integer deviceId,

        @NotNull(message = "사용자 ID는 필수입니다.")
        Integer userId,

        @NotNull(message = "지점 ID는 필수입니다.")
        Integer centerId,

        Integer requestManagerId,

        @Size(max = 50)
        String requestManagerNameSnapshot,

        Integer approvalManagerId,

        @Size(max = 50)
        String approvalManagerNameSnapshot,

        LocalDateTime plannedStartAt,

        LocalDateTime returnDueAt,

        LocalDateTime receivedAt,

        LocalDateTime returnedAt,

        @NotBlank(message = "착용 여부는 필수입니다.")
        @Size(max = 1)
        String wearingYn,

        @NotBlank(message = "임대 상태 코드는 필수입니다.")
        @Size(max = 30)
        String rentalStatusCd,

        @Size(max = 30)
        String approvalStatusCd,

        String remark
) {
}