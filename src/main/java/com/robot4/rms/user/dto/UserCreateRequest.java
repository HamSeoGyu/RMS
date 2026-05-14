package com.robot4.rms.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserCreateRequest(

        @NotBlank(message = "사용자명은 필수입니다.")
        @Size(max = 50, message = "사용자명은 50자 이하이어야 합니다.")
        String userName,

        @NotBlank(message = "사용자 연락처는 필수입니다.")
        @Size(max = 30, message = "사용자 연락처는 30자 이하이어야 합니다.")
        String userPhone,

        @NotNull(message = "생년월일은 필수입니다.")
        LocalDate birthDate,

        @Size(max = 10, message = "성별은 10자 이하이어야 합니다.")
        String gender,

        @Size(max = 200, message = "주소는 200자 이하이어야 합니다.")
        String address,

        @Size(max = 150, message = "상세주소는 150자 이하이어야 합니다.")
        String addressDetail,

        @Size(max = 10, message = "우편번호는 10자 이하이어야 합니다.")
        String zipCode,

        LocalDateTime joinedAt,

        String remark
) {
}