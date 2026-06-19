package com.robot4.rms.biometric.entity;

import com.robot4.rms.biometric.dto.BiometricLogCreateRequest;
import com.robot4.rms.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "biometric_log",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_biometric_log_daily",
                columnNames = {"device_id", "user_id", "log_date"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BiometricLog extends BaseEntity {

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

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn;

    public static BiometricLog of(BiometricLogCreateRequest request, String remark) {
        BiometricLog log = new BiometricLog();

        log.deviceId = request.getDeviceId();
        log.rentalId = request.getRentalId();
        log.userId = request.getUserId();
        log.logDate = request.getLogDate();
        log.dailyUsageMins = request.getDailyUsageMins();
        log.avgRespRate = request.getAvgRespRate();
        log.dailySteps = request.getDailySteps();
        log.remark = remark;
        log.deletedYn = "N";
        log.activeYn = "Y";

        return log;
    }

    /** receiveCurrentStatus 내부에서 자동 생성용 */
    public static BiometricLog ofAuto(
            Integer deviceId,
            Long rentalId,
            Integer userId,
            LocalDate logDate,
            BigDecimal respRate,
            Integer stepCount
    ) {
        BiometricLog log = new BiometricLog();

        log.deviceId = deviceId;
        log.rentalId = rentalId;
        log.userId = userId;
        log.logDate = logDate;
        log.dailyUsageMins = 0;
        log.avgRespRate = respRate;
        log.dailySteps = stepCount == null ? 0 : stepCount;
        log.remark = "생체 현재상태 수신으로 자동 생성";
        log.deletedYn = "N";
        log.activeYn = "Y";

        return log;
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
        if (deviceId != null) { this.deviceId = deviceId; }
        if (rentalId != null) { this.rentalId = rentalId; }
        if (userId != null) { this.userId = userId; }
        if (logDate != null) { this.logDate = logDate; }
        if (dailyUsageMins != null) { this.dailyUsageMins = dailyUsageMins; }
        if (avgRespRate != null) { this.avgRespRate = avgRespRate; }
        if (dailySteps != null) { this.dailySteps = dailySteps; }
        if (remark != null) { this.remark = remark; }
    }

    public void applyReceivedStatus(BigDecimal respRate, Integer stepCount) {
        if (respRate != null) { this.avgRespRate = respRate; }
        if (stepCount != null) { this.dailySteps = stepCount; }
    }

    public void delete() {
        LocalDateTime now = LocalDateTime.now();
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = now;
    }
}