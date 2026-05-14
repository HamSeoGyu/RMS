package com.robot4.rms.global.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BusinessException(ErrorCode errorCode, String detailMessage) {
        super(buildMessage(errorCode, detailMessage));
        this.errorCode = errorCode;
    }

    private static String buildMessage(ErrorCode errorCode, String detailMessage) {
        if (detailMessage == null || detailMessage.isBlank()) {
            return errorCode.getMessage();
        }

        return errorCode.getMessage() + " " + detailMessage;
    }
}