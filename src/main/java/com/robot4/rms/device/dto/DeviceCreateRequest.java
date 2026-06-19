package com.robot4.rms.device.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceCreateRequest {

        @NotNull(message = "모델 버전 ID는 필수입니다.")
        private Integer modelVersionId;

        @NotNull(message = "지점 ID는 필수입니다.")
        private Integer centerId;

        @NotBlank(message = "디바이스 ID는 필수입니다.")
        @Size(max = 100, message = "디바이스 ID는 100자 이하로 입력해 주세요.")
        private String deviceNo;

        @NotBlank(message = "디바이스 상태 코드는 필수입니다.")
        @Size(max = 30)
        private String deviceStatusCd;

        @NotBlank(message = "임대 가능 상태 코드는 필수입니다.")
        @Size(max = 30)
        private String rentalAvailabilityCd;

        @Min(value = 0, message = "배터리는 0 이상이어야 합니다.")
        @Max(value = 100, message = "배터리는 100 이하이어야 합니다.")
        private Integer batteryLevel;

        private LocalDateTime warehousedAt;

        private String remark;

        private LocalDateTime sentToCenterAt;

        @Size(max = 30)
        private String shipmentStatusCd;

        private LocalDateTime replacedAt;

        private String replacementReason;
}