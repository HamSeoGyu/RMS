package com.robot4.rms.emergency.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "emergency_log")
public class EmergencyLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "emergency_log_id")
    private Long emergencyLogId;

    @Column(name = "device_id", nullable = false)
    private Integer deviceId;

    @Column(name = "rental_id", nullable = false)
    private Long rentalId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    @Column(name = "emergency_type_cd", nullable = false, length = 30)
    private String emergencyTypeCd;

    @Column(name = "severity_cd", length = 30)
    private String severityCd;

    @Column(name = "action_status_cd", length = 30)
    private String actionStatusCd;

    @Column(name = "resp_rate_at_event")
    private Integer respRateAtEvent;

    @Column(name = "action_content", columnDefinition = "TEXT")
    private String actionContent;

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

    protected EmergencyLog() {
    }

    private EmergencyLog(
            Integer deviceId,
            Long rentalId,
            Integer userId,
            LocalDateTime occurredAt,
            String emergencyTypeCd,
            String severityCd,
            String actionStatusCd,
            Integer respRateAtEvent,
            String actionContent,
            String remark
    ) {
        LocalDateTime now = LocalDateTime.now();

        this.deviceId = deviceId;
        this.rentalId = rentalId;
        this.userId = userId;
        this.occurredAt = occurredAt;
        this.emergencyTypeCd = emergencyTypeCd;
        this.severityCd = severityCd;
        this.actionStatusCd = actionStatusCd;
        this.respRateAtEvent = respRateAtEvent;
        this.actionContent = actionContent;
        this.remark = remark;

        this.createdAt = now;
        this.updatedAt = now;
        this.deletedYn = "N";
        this.activeYn = "Y";
    }

    public static EmergencyLog create(
            Integer deviceId,
            Long rentalId,
            Integer userId,
            LocalDateTime occurredAt,
            String emergencyTypeCd,
            String severityCd,
            String actionStatusCd,
            Integer respRateAtEvent,
            String actionContent,
            String remark
    ) {
        return new EmergencyLog(
                deviceId,
                rentalId,
                userId,
                occurredAt,
                emergencyTypeCd,
                severityCd,
                actionStatusCd,
                respRateAtEvent,
                actionContent,
                remark
        );
    }

    public void update(
            Integer deviceId,
            Long rentalId,
            Integer userId,
            LocalDateTime occurredAt,
            String emergencyTypeCd,
            String severityCd,
            String actionStatusCd,
            Integer respRateAtEvent,
            String actionContent,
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

        if (occurredAt != null) {
            this.occurredAt = occurredAt;
        }

        if (emergencyTypeCd != null) {
            this.emergencyTypeCd = emergencyTypeCd;
        }

        if (severityCd != null) {
            this.severityCd = severityCd;
        }

        if (actionStatusCd != null) {
            this.actionStatusCd = actionStatusCd;
        }

        if (respRateAtEvent != null) {
            this.respRateAtEvent = respRateAtEvent;
        }

        if (actionContent != null) {
            this.actionContent = actionContent;
        }

        if (remark != null) {
            this.remark = remark;
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getEmergencyLogId() {
        return emergencyLogId;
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