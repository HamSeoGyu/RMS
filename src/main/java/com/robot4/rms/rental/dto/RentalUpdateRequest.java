package com.robot4.rms.rental.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record RentalUpdateRequest(

        Integer deviceId,

        Integer userId,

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

        @Size(max = 1)
        String wearingYn,

        @Size(max = 30)
        String rentalStatusCd,

        @Size(max = 30)
        String approvalStatusCd,

        String remark
) {
}