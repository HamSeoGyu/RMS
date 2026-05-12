package com.robot4.rms.device.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record DeviceUpdateRequest(

        Integer modelVersionId,

        Integer centerId,

        @Size(max = 100, message = "디바이스 ID는 100자 이하로 입력해 주세요.")
        String deviceNo,

        @Size(max = 30)
        String deviceStatusCd,

        @Size(max = 30)
        String rentalAvailabilityCd,

        @Min(value = 0, message = "배터리는 0 이상이어야 합니다.")
        @Max(value = 100, message = "배터리는 100 이하이어야 합니다.")
        Integer batteryLevel,

        LocalDateTime warehousedAt,

        String remark,

        LocalDateTime sentToCenterAt,

        @Size(max = 30)
        String shipmentStatusCd,

        LocalDateTime replacedAt,

        String replacementReason
) {
}