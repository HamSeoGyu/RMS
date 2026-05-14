package com.robot4.rms.global.util;

import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;

public final class TextUtils {

    private TextUtils() {
    }

    public static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    public static String requireText(String value, String message) {
        String normalized = normalize(value);

        if (normalized == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, message);
        }

        return normalized;
    }

    public static String normalizeYn(String value, String defaultValue) {
        String normalized = normalize(value);

        if (normalized == null) {
            return defaultValue;
        }

        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "activeYn은 Y 또는 N만 사용할 수 있습니다.");
        }

        return normalized;
    }

    public static String normalizeYnNullable(String value) {
        String normalized = normalize(value);

        if (normalized == null) {
            return null;
        }

        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "activeYn은 Y 또는 N만 사용할 수 있습니다.");
        }

        return normalized;
    }
}