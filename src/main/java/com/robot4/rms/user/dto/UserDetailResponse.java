package com.robot4.rms.user.dto;

import com.robot4.rms.user.entity.AppUser;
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
    public static UserDetailResponse from(AppUser user) {
        return new UserDetailResponse(
                user.getUserId(),
                user.getUserName(),
                user.getUserPhone(),
                user.getBirthDate(),
                user.getGender(),
                user.getAddress(),
                user.getAddressDetail(),
                user.getZipCode(),
                user.getJoinedAt(),
                user.getRemark(),
                user.getActiveYn(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}