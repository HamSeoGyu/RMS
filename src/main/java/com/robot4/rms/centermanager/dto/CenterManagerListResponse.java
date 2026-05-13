package com.robot4.rms.centermanager.dto;

import java.time.LocalDateTime;

public record CenterManagerListResponse(
        Integer managerId,
        Integer centerId,
        String managerName,
        String managerRole,
        String managerPhone,
        String activeYn,
        LocalDateTime createdAt
) {}
