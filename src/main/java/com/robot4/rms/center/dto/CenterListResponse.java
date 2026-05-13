package com.robot4.rms.center.dto;

import java.time.LocalDateTime;

public record CenterListResponse(
        Integer centerId,
        String centerName,
        String centerTypeCd,
        String activeYn,
        LocalDateTime createdAt
) {}
