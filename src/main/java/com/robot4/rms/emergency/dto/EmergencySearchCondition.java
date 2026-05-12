package com.robot4.rms.emergency.dto;

import java.time.LocalDateTime;

public record EmergencySearchCondition(
        Integer centerId,
        Integer modelId,
        Integer userId,
        String emergencyTypeCd,
        String severityCd,
        String actionStatusCd,
        String searchKeyword,
        LocalDateTime fromAt
) {
}