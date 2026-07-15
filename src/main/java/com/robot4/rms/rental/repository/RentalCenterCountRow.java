package com.robot4.rms.rental.repository;

public interface RentalCenterCountRow {

    Integer getCenterId();

    String getCenterName();

    Long getTotalDeviceCount();

    Long getRentedDeviceCount();

    Long getAvailableDeviceCount();
}