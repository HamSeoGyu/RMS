package com.robot4.rms.user.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserListResponse(
        Integer userId,
        String userName,
        String userPhone,
        LocalDate birthDate,
        String gender,
        String activeYn,
        LocalDateTime joinedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}