package com.robot4.rms.asrequest.dto;

import java.time.LocalDateTime;

public record AsRequestSearchCondition(
        Integer deviceId,
        Integer userId,
        Integer centerId,
        String requestTypeCd,
        String requestStatusCd,
        String searchKeyword,
        LocalDateTime receivedFrom,
        LocalDateTime receivedTo
) {
}