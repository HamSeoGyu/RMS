package com.robot4.rms.code.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor  // 추가
@AllArgsConstructor // 추가
public class CodeDetailUpdateRequest {

        @Size(max = 100, message = "코드명은 100자 이하이어야 합니다.")
        private String codeName;

        private Integer sortOrder;

        @Size(max = 1, message = "activeYn은 Y 또는 N이어야 합니다.")
        private String activeYn;

        private String remark;
}