package com.robot4.rms.user.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserDetailResponse(
        Integer userId,
        String userName,
        String userPhone,
        LocalDate birthDate,
        String gender,
        String address,
        String addressDetail,
        String zipCode,
        LocalDateTime joinedAt,
        String remark,
        String activeYn,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}