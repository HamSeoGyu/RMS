package com.robot4.rms.file.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor  // 추가
@AllArgsConstructor // 추가
public class ManualFileUpdateRequest {

        @Size(max = 255, message = "원본 파일명은 255자 이하이어야 합니다.")
        private String originalFileName;

        @Size(max = 1, message = "activeYn은 Y 또는 N이어야 합니다.")
        private String activeYn;
}