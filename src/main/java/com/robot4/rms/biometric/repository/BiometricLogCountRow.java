package com.robot4.rms.biometric.repository;

import java.math.BigDecimal;

public interface BiometricLogCountRow {

    Long getTotalLogCount();

    Long getTodayLogCount();

    Long getUserCount();

    Long getDeviceCount();

    Long getTotalUsageMins();

    BigDecimal getAvgRespRate();

    Long getTotalSteps();
}