package com.robot4.rms.biometric.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "biometric_current_status")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BiometricCurrentStatus {

    @Id
    @Column(name = "device_id")
    private Integer deviceId;

    @Column(name = "rental_id", nullable = false)
    private Long rentalId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "battery_level")
    private Integer batteryLevel;

    @Column(name = "wearing_yn", nullable = false, length = 1)
    private String wearingYn;

    @Column(name = "resp_rate", precision = 5, scale = 2)
    private BigDecimal respRate;

    @Column(name = "heart_rate")
    private Integer heartRate;

    @Column(name = "step_count")
    private Integer stepCount;

    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "location_address", length = 255)
    private String locationAddress;

    @Column(name = "last_received_at", nullable = false)
    private LocalDateTime lastReceivedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn;

    private BiometricCurrentStatus(
            Integer deviceId,
            Long rentalId,
            Integer userId,
            Integer batteryLevel,
            String wearingYn,
            BigDecimal respRate,
            Integer heartRate,
            Integer stepCount,
            BigDecimal latitude,
            BigDecimal longitude,
            String locationAddress,
            LocalDateTime lastReceivedAt
    ) {
        LocalDateTime now = LocalDateTime.now();

        this.deviceId = deviceId;
        this.rentalId = rentalId;
        this.userId = userId;
        this.batteryLevel = batteryLevel;
        this.wearingYn = wearingYn;
        this.respRate = respRate;
        this.heartRate = heartRate;
        this.stepCount = stepCount;
        this.latitude = latitude;
        this.longitude = longitude;
        this.locationAddress = locationAddress;
        this.lastReceivedAt = lastReceivedAt == null ? now : lastReceivedAt;

        this.createdAt = now;
        this.updatedAt = now;
        this.deletedYn = "N";
        this.activeYn = "Y";
    }

    public static BiometricCurrentStatus create(
            Integer deviceId,
            Long rentalId,
            Integer userId,
            Integer batteryLevel,
            String wearingYn,
            BigDecimal respRate,
            Integer heartRate,
            Integer stepCount,
            BigDecimal latitude,
            BigDecimal longitude,
            String locationAddress,
            LocalDateTime lastReceivedAt
    ) {
        return new BiometricCurrentStatus(
                deviceId,
                rentalId,
                userId,
                batteryLevel,
                wearingYn,
                respRate,
                heartRate,
                stepCount,
                latitude,
                longitude,
                locationAddress,
                lastReceivedAt
        );
    }

    public void receive(
            Long rentalId,
            Integer userId,
            Integer batteryLevel,
            String wearingYn,
            BigDecimal respRate,
            Integer heartRate,
            Integer stepCount,
            BigDecimal latitude,
            BigDecimal longitude,
            String locationAddress,
            LocalDateTime lastReceivedAt
    ) {
        if (rentalId != null) {
            this.rentalId = rentalId;
        }

        if (userId != null) {
            this.userId = userId;
        }

        if (batteryLevel != null) {
            this.batteryLevel = batteryLevel;
        }

        if (wearingYn != null) {
            this.wearingYn = wearingYn;
        }

        if (respRate != null) {
            this.respRate = respRate;
        }

        if (heartRate != null) {
            this.heartRate = heartRate;
        }

        if (stepCount != null) {
            this.stepCount = stepCount;
        }

        if (latitude != null) {
            this.latitude = latitude;
        }

        if (longitude != null) {
            this.longitude = longitude;
        }

        if (locationAddress != null) {
            this.locationAddress = locationAddress;
        }

        this.lastReceivedAt = lastReceivedAt == null ? LocalDateTime.now() : lastReceivedAt;
        this.updatedAt = LocalDateTime.now();
        this.deletedYn = "N";
        this.deletedAt = null;
        this.activeYn = "Y";
    }

}