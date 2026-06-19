package com.robot4.rms.emergency.entity;

import com.robot4.rms.emergency.dto.EmergencyLogCreateRequest;
import com.robot4.rms.emergency.dto.EmergencyLogReceiveRequest;
import com.robot4.rms.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "emergency_log")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmergencyLog extends BaseEntity {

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

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn;

    public static EmergencyLog of(
            EmergencyLogCreateRequest request,
            String emergencyTypeCd,
            String severityCd,
            String actionStatusCd,
            String actionContent,
            String remark
    ) {
        EmergencyLog log = new EmergencyLog();

        log.deviceId = request.getDeviceId();
        log.rentalId = request.getRentalId();
        log.userId = request.getUserId();
        log.occurredAt = request.getOccurredAt();
        log.emergencyTypeCd = emergencyTypeCd;
        log.severityCd = severityCd;
        log.actionStatusCd = actionStatusCd;
        log.respRateAtEvent = request.getRespRateAtEvent();
        log.actionContent = actionContent;
        log.remark = remark;
        log.deletedYn = "N";
        log.activeYn = "Y";

        return log;
    }

    public static EmergencyLog ofReceive(
            EmergencyLogReceiveRequest request,
            LocalDateTime occurredAt,
            String emergencyTypeCd,
            String actionStatusCd,
            String severityCd,
            String actionContent,
            String remark
    ) {
        EmergencyLog log = new EmergencyLog();

        log.deviceId = request.getDeviceId();
        log.rentalId = request.getRentalId();
        log.userId = request.getUserId();
        log.occurredAt = occurredAt;
        log.emergencyTypeCd = emergencyTypeCd;
        log.severityCd = severityCd;
        log.actionStatusCd = actionStatusCd;
        log.respRateAtEvent = request.getRespRateAtEvent();
        log.actionContent = actionContent;
        log.remark = remark;
        log.deletedYn = "N";
        log.activeYn = "Y";

        return log;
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
        if (deviceId != null) { this.deviceId = deviceId; }
        if (rentalId != null) { this.rentalId = rentalId; }
        if (userId != null) { this.userId = userId; }
        if (occurredAt != null) { this.occurredAt = occurredAt; }
        if (emergencyTypeCd != null) { this.emergencyTypeCd = emergencyTypeCd; }
        if (severityCd != null) { this.severityCd = severityCd; }
        if (actionStatusCd != null) { this.actionStatusCd = actionStatusCd; }
        if (respRateAtEvent != null) { this.respRateAtEvent = respRateAtEvent; }
        if (actionContent != null) { this.actionContent = actionContent; }
        if (remark != null) { this.remark = remark; }
    }

    public void delete() {
        LocalDateTime now = LocalDateTime.now();
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = now;
    }
}