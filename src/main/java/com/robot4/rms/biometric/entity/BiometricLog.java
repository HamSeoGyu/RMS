package com.robot4.rms.biometric.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "biometric_log")
public class BiometricLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long logId;

    @Column(name = "device_id", nullable = false)
    private Integer deviceId;

    @Column(name = "rental_id", nullable = false)
    private Long rentalId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(name = "daily_usage_mins", nullable = false)
    private Integer dailyUsageMins;

    @Column(name = "avg_resp_rate")
    private BigDecimal avgRespRate;

    @Column(name = "daily_steps", nullable = false)
    private Integer dailySteps;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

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

    protected BiometricLog() {
    }

    private BiometricLog(
            Integer deviceId,
            Long rentalId,
            Integer userId,
            LocalDate logDate,
            Integer dailyUsageMins,
            BigDecimal avgRespRate,
            Integer dailySteps,
            String remark
    ) {
        LocalDateTime now = LocalDateTime.now();

        this.deviceId = deviceId;
        this.rentalId = rentalId;
        this.userId = userId;
        this.logDate = logDate;
        this.dailyUsageMins = dailyUsageMins;
        this.avgRespRate = avgRespRate;
        this.dailySteps = dailySteps;
        this.remark = remark;

        this.createdAt = now;
        this.updatedAt = now;
        this.deletedYn = "N";
        this.activeYn = "Y";
    }

    public static BiometricLog create(
            Integer deviceId,
            Long rentalId,
            Integer userId,
            LocalDate logDate,
            Integer dailyUsageMins,
            BigDecimal avgRespRate,
            Integer dailySteps,
            String remark
    ) {
        return new BiometricLog(
                deviceId,
                rentalId,
                userId,
                logDate,
                dailyUsageMins,
                avgRespRate,
                dailySteps,
                remark
        );
    }

    public void update(
            Integer deviceId,
            Long rentalId,
            Integer userId,
            LocalDate logDate,
            Integer dailyUsageMins,
            BigDecimal avgRespRate,
            Integer dailySteps,
            String remark
    ) {
        if (deviceId != null) {
            this.deviceId = deviceId;
        }

        if (rentalId != null) {
            this.rentalId = rentalId;
        }

        if (userId != null) {
            this.userId = userId;
        }

        if (logDate != null) {
            this.logDate = logDate;
        }

        if (dailyUsageMins != null) {
            this.dailyUsageMins = dailyUsageMins;
        }

        if (avgRespRate != null) {
            this.avgRespRate = avgRespRate;
        }

        if (dailySteps != null) {
            this.dailySteps = dailySteps;
        }

        if (remark != null) {
            this.remark = remark;
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void applyReceivedStatus(
            BigDecimal respRate,
            Integer stepCount
    ) {
        if (respRate != null) {
            this.avgRespRate = respRate;
        }

        if (stepCount != null) {
            this.dailySteps = stepCount;
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getLogId() {
        return logId;
    }

    public Integer getDeviceId() {
        return deviceId;
    }

    public Long getRentalId() {
        return rentalId;
    }

    public Integer getUserId() {
        return userId;
    }
}