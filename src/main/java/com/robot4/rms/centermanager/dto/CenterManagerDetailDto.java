package com.robot4.rms.centermanager.dto;

import java.time.LocalDateTime;

public record CenterManagerDetailDto(
        Integer managerId,
        Integer centerId,
        String managerName,
        String managerRole,
        String managerTypeCd,
        String managerPhone,
        String managerEmail,
        Integer sortOrder,
        String remark,
        String activeYn,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}