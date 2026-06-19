package com.robot4.rms.user.dto;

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
public class UserActivationUpdateRequest {

        @NotBlank(message = "activeYn은 필수입니다.")
        @Size(max = 1, message = "activeYn은 Y 또는 N이어야 합니다.")
        private String activeYn;
}