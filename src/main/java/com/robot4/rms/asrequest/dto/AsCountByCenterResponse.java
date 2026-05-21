package com.robot4.rms.asrequest.dto;

public record AsCountByCenterResponse(
        Integer centerId,
        String centerName,
        long deviceCount,
        long asTotalCount,
        long asReceivedCount,
        long asInProgressCount
) {
}