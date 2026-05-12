package com.robot4.rms.device.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record DeviceCreateRequest(

        @NotNull(message = "모델 버전 ID는 필수입니다.")
        Integer modelVersionId,

        @NotNull(message = "지점 ID는 필수입니다.")
        Integer centerId,

        @NotBlank(message = "디바이스 ID는 필수입니다.")
        @Size(max = 100, message = "디바이스 ID는 100자 이하로 입력해 주세요.")
        String deviceNo,

        @NotBlank(message = "디바이스 상태 코드는 필수입니다.")
        @Size(max = 30)
        String deviceStatusCd,

        @NotBlank(message = "임대 가능 상태 코드는 필수입니다.")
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