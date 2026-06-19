package com.robot4.rms.code.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor  // 추가
@AllArgsConstructor // 추가
public class CodeGroupCreateRequest {

        @NotBlank(message = "코드 그룹 코드는 필수입니다.")
        @Size(max = 50, message = "코드 그룹 코드는 50자 이하이어야 합니다.")
        private String codeGroupCd;

        @NotBlank(message = "코드 그룹명은 필수입니다.")
        @Size(max = 100, message = "코드 그룹명은 100자 이하이어야 합니다.")
        private String codeGroupName;

        @Size(max = 1, message = "activeYn은 Y 또는 N이어야 합니다.")
        private String activeYn;

        private String remark;
}