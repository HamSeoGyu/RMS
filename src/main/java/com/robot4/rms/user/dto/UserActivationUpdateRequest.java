package com.robot4.rms.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserActivationUpdateRequest(

        @NotBlank(message = "activeYn은 필수입니다.")
        @Size(max = 1, message = "activeYn은 Y 또는 N이어야 합니다.")
        String activeYn
) {
}