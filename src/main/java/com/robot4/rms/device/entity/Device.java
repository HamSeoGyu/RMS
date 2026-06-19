package com.robot4.rms.device.entity;

import com.robot4.rms.center.entity.Center;
import com.robot4.rms.device.dto.DeviceCreateRequest;
import com.robot4.rms.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "device")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Device extends BaseEntity {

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

    @Column(name = "device_no", nullable = false, length = 100, unique = true)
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

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn;

    public static Device of(
            DeviceCreateRequest request,
            DeviceModelVersion modelVersion,
            Center center,
            String deviceNo,
            String deviceStatusCd,
            String rentalAvailabilityCd
    ) {
        Device device = new Device();

        device.modelVersion = modelVersion;
        device.center = center;
        device.deviceNo = deviceNo;
        device.deviceStatusCd = deviceStatusCd;
        device.rentalAvailabilityCd = rentalAvailabilityCd;
        device.batteryLevel = request.getBatteryLevel();
        device.warehousedAt = request.getWarehousedAt();
        device.remark = request.getRemark();
        device.sentToCenterAt = request.getSentToCenterAt();
        device.shipmentStatusCd = request.getShipmentStatusCd();
        device.replacedAt = request.getReplacedAt();
        device.replacementReason = request.getReplacementReason();
        device.statusUpdatedAt = LocalDateTime.now();
        device.deletedYn = "N";
        device.activeYn = "Y";

        return device;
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
    }

    public void delete() {
        LocalDateTime now = LocalDateTime.now();
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = now;
        this.statusUpdatedAt = now;
    }

    public void applyRentalStatus(String rentalStatusCd, LocalDateTime receivedAt) {
        if (rentalStatusCd == null || rentalStatusCd.isBlank()) {
            return;
        }

        switch (rentalStatusCd) {
            case "REQUESTED" -> {
                this.rentalAvailabilityCd = "UNAVAILABLE";
            }

            case "APPROVED", "RENTAL_APPROVED", "RECEIVED", "IN_USE",
                 "RETURN_REQUEST", "RETURN_REQUESTED", "RETURNING" -> {
                this.rentalAvailabilityCd = "RENTED";

                if (receivedAt != null) {
                    this.lastRentedAt = receivedAt;
                } else if (("RECEIVED".equals(rentalStatusCd) || "IN_USE".equals(rentalStatusCd))
                        && this.lastRentedAt == null) {
                    this.lastRentedAt = LocalDateTime.now();
                }
            }

            default -> {
                return;
            }
        }

        this.statusUpdatedAt = LocalDateTime.now();
    }

    public void markRentalAvailable() {
        changeRentalAvailability("AVAILABLE");
    }

    private void changeRentalAvailability(String newRentalAvailabilityCd) {
        if (!Objects.equals(this.rentalAvailabilityCd, newRentalAvailabilityCd)) {
            this.rentalAvailabilityCd = newRentalAvailabilityCd;
            this.statusUpdatedAt = LocalDateTime.now();
        }
    }
}