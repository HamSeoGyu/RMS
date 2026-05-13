package com.robot4.rms.code.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CodeDetailCreateRequest(

        @NotNull(message = "코드 그룹 ID는 필수입니다.")
        Integer codeId,

        @NotBlank(message = "코드값은 필수입니다.")
        @Size(max = 50, message = "코드값은 50자 이하이어야 합니다.")
        String codeValueCd,

        @NotBlank(message = "코드명은 필수입니다.")
        @Size(max = 100, message = "코드명은 100자 이하이어야 합니다.")
        String codeName,

        Integer sortOrder,

        @Size(max = 1, message = "activeYn은 Y 또는 N이어야 합니다.")
        String activeYn,

        String remark
) {
}