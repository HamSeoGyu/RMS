package com.robot4.rms.biometric.repository;

public interface BiometricModelCountRow {

    Integer getModelId();

    String getModelName();

    Long getTotalDeviceCount();

    Long getUsingDeviceCount();
}