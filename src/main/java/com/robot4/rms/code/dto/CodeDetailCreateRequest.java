package com.robot4.rms.code.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor  // 추가
@AllArgsConstructor // 추가
public class CodeDetailCreateRequest {

        @NotNull(message = "코드 그룹 ID는 필수입니다.")
        private Integer codeId;

        @NotBlank(message = "코드값은 필수입니다.")
        @Size(max = 50, message = "코드값은 50자 이하이어야 합니다.")
        private String codeValueCd;

        @NotBlank(message = "코드명은 필수입니다.")
        @Size(max = 100, message = "코드명은 100자 이하이어야 합니다.")
        private String codeName;

        private Integer sortOrder;

        @Size(max = 1, message = "activeYn은 Y 또는 N이어야 합니다.")
        private String activeYn;

        private String remark;
}