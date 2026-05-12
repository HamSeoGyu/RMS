package com.robot4.rms.device.entity;

import com.robot4.rms.center.entity.Center;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "device")
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "device_id")
    private Integer deviceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_version_id", nullable = false)
    private DeviceModelVersion modelVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "center_id", nullable = false)
    private Center center;

    @Column(name = "sent_to_center_at")
    private LocalDateTime sentToCenterAt;

    @Column(name = "shipment_status_cd", length = 30)
    private String shipmentStatusCd;

    @Column(name = "device_no", nullable = false, length = 100)
    private String deviceNo;

    @Column(name = "device_status_cd", nullable = false, length = 30)
    private String deviceStatusCd;

    @Column(name = "rental_availability_cd", nullable = false, length = 30)
    private String rentalAvailabilityCd;

    @Column(name = "battery_level")
    private Integer batteryLevel;

    @Column(name = "warehoused_at")
    private LocalDateTime warehousedAt;

    @Column(name = "last_rented_at")
    private LocalDateTime lastRentedAt;

    @Column(name = "last_as_at")
    private LocalDateTime lastAsAt;

    @Column(name = "disposed_at")
    private LocalDateTime disposedAt;

    @Column(name = "disposal_reason_cd", length = 30)
    private String disposalReasonCd;

    @Column(name = "disposal_reason_detail", columnDefinition = "TEXT")
    private String disposalReasonDetail;

    @Column(name = "replaced_at")
    private LocalDateTime replacedAt;

    @Column(name = "replacement_reason", columnDefinition = "TEXT")
    private String replacementReason;

    @Column(name = "status_updated_at")
    private LocalDateTime statusUpdatedAt;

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

    protected Device() {
    }

    private Device(
            DeviceModelVersion modelVersion,
            Center center,
            String deviceNo,
            String deviceStatusCd,
            String rentalAvailabilityCd,
            Integer batteryLevel,
            LocalDateTime warehousedAt,
            String remark,
            LocalDateTime sentToCenterAt,
            String shipmentStatusCd,
            LocalDateTime replacedAt,
            String replacementReason
    ) {
        LocalDateTime now = LocalDateTime.now();

        this.modelVersion = modelVersion;
        this.center = center;
        this.deviceNo = deviceNo;
        this.deviceStatusCd = deviceStatusCd;
        this.rentalAvailabilityCd = rentalAvailabilityCd;
        this.batteryLevel = batteryLevel;
        this.warehousedAt = warehousedAt;
        this.remark = remark;

        this.sentToCenterAt = sentToCenterAt;
        this.shipmentStatusCd = shipmentStatusCd;
        this.replacedAt = replacedAt;
        this.replacementReason = replacementReason;

        this.statusUpdatedAt = now;
        this.createdAt = now;
        this.updatedAt = now;
        this.deletedYn = "N";
        this.activeYn = "Y";
    }

    public static Device create(
            DeviceModelVersion modelVersion,
            Center center,
            String deviceNo,
            String deviceStatusCd,
            String rentalAvailabilityCd,
            Integer batteryLevel,
            LocalDateTime warehousedAt,
            String remark,
            LocalDateTime sentToCenterAt,
            String shipmentStatusCd,
            LocalDateTime replacedAt,
            String replacementReason
    ) {
        return new Device(
                modelVersion,
                center,
                deviceNo,
                deviceStatusCd,
                rentalAvailabilityCd,
                batteryLevel,
                warehousedAt,
                remark,
                sentToCenterAt,
                shipmentStatusCd,
                replacedAt,
                replacementReason
        );
    }

    public void update(
            DeviceModelVersion modelVersion,
            Center center,
            String deviceNo,
            String deviceStatusCd,
            String rentalAvailabilityCd,
            Integer batteryLevel,
            LocalDateTime warehousedAt,
            String remark,
            LocalDateTime sentToCenterAt,
            String shipmentStatusCd,
            LocalDateTime replacedAt,
            String replacementReason
    ) {
        boolean statusChanged = false;

        if (modelVersion != null) {
            this.modelVersion = modelVersion;
        }

        if (center != null) {
            this.center = center;
        }

        if (deviceNo != null) {
            this.deviceNo = deviceNo;
        }

        if (deviceStatusCd != null) {
            if (!Objects.equals(this.deviceStatusCd, deviceStatusCd)) {
                statusChanged = true;
            }
            this.deviceStatusCd = deviceStatusCd;
        }

        if (rentalAvailabilityCd != null) {
            if (!Objects.equals(this.rentalAvailabilityCd, rentalAvailabilityCd)) {
                statusChanged = true;
            }
            this.rentalAvailabilityCd = rentalAvailabilityCd;
        }

        if (shipmentStatusCd != null) {
            if (!Objects.equals(this.shipmentStatusCd, shipmentStatusCd)) {
                statusChanged = true;
            }
            this.shipmentStatusCd = shipmentStatusCd;
        }

        if (batteryLevel != null) {
            this.batteryLevel = batteryLevel;
        }

        if (warehousedAt != null) {
            this.warehousedAt = warehousedAt;
        }

        if (remark != null) {
            this.remark = remark;
        }

        if (sentToCenterAt != null) {
            this.sentToCenterAt = sentToCenterAt;
        }

        if (replacedAt != null) {
            this.replacedAt = replacedAt;
        }

        if (replacementReason != null) {
            this.replacementReason = replacementReason;
        }

        if (statusChanged) {
            this.statusUpdatedAt = LocalDateTime.now();
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.statusUpdatedAt = LocalDateTime.now();
    }

    public Integer getDeviceId() {
        return deviceId;
    }

    public String getDeviceNo() {
        return deviceNo;
    }

    public void applyRentalStatus(String rentalStatusCd, LocalDateTime receivedAt) {
        if (rentalStatusCd == null || rentalStatusCd.isBlank()) {
            return;
        }

        switch (rentalStatusCd) {
            case "REQUESTED" -> changeRentalAvailability("UNAVAILABLE");

            case "RENTAL_APPROVED", "RECEIVED", "IN_USE", "RETURN_REQUEST", "RETURNING" -> {
                changeRentalAvailability("RENTED");

                if (receivedAt != null) {
                    this.lastRentedAt = receivedAt;
                } else if ("IN_USE".equals(rentalStatusCd) && this.lastRentedAt == null) {
                    this.lastRentedAt = LocalDateTime.now();
                }
            }

            case "RETURNED", "CANCELLED" -> changeRentalAvailability("AVAILABLE");

            default -> {
                // 정의되지 않은 임대 상태는 디바이스 상태를 바꾸지 않습니다.
            }
        }
    }

    public void markRentalAvailable() {
        changeRentalAvailability("AVAILABLE");
    }

    private void changeRentalAvailability(String newRentalAvailabilityCd) {
        if (!Objects.equals(this.rentalAvailabilityCd, newRentalAvailabilityCd)) {
            this.rentalAvailabilityCd = newRentalAvailabilityCd;
            this.statusUpdatedAt = LocalDateTime.now();
        }

        this.updatedAt = LocalDateTime.now();
    }
}