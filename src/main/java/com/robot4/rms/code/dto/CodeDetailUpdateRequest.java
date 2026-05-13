package com.robot4.rms.code.dto;

import jakarta.validation.constraints.Size;

public record CodeDetailUpdateRequest(

        @Size(max = 100, message = "코드명은 100자 이하이어야 합니다.")
        String codeName,

        Integer sortOrder,

        @Size(max = 1, message = "activeYn은 Y 또는 N이어야 합니다.")
        String activeYn,

        String remark
) {
}