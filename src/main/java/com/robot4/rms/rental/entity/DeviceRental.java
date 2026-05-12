package com.robot4.rms.rental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_rental")
public class DeviceRental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rental_id")
    private Long rentalId;

    @Column(name = "device_id", nullable = false)
    private Integer deviceId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "center_id", nullable = false)
    private Integer centerId;

    @Column(name = "request_manager_id")
    private Integer requestManagerId;

    @Column(name = "request_manager_name_snapshot", length = 50)
    private String requestManagerNameSnapshot;

    @Column(name = "approval_manager_id")
    private Integer approvalManagerId;

    @Column(name = "approval_manager_name_snapshot", length = 50)
    private String approvalManagerNameSnapshot;

    @Column(name = "planned_start_at")
    private LocalDateTime plannedStartAt;

    @Column(name = "return_due_at")
    private LocalDateTime returnDueAt;

    @Column(name = "received_at")
    private LocalDateTime receivedAt;

    @Column(name = "returned_at")
    private LocalDateTime returnedAt;

    @Column(name = "wearing_yn", nullable = false, length = 1)
    private String wearingYn;

    @Column(name = "rental_status_cd", nullable = false, length = 30)
    private String rentalStatusCd;

    @Column(name = "approval_status_cd", length = 30)
    private String approvalStatusCd;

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

    protected DeviceRental() {
    }

    private DeviceRental(
            Integer deviceId,
            Integer userId,
            Integer centerId,
            Integer requestManagerId,
            String requestManagerNameSnapshot,
            Integer approvalManagerId,
            String approvalManagerNameSnapshot,
            LocalDateTime plannedStartAt,
            LocalDateTime returnDueAt,
            LocalDateTime receivedAt,
            LocalDateTime returnedAt,
            String wearingYn,
            String rentalStatusCd,
            String approvalStatusCd,
            String remark
    ) {
        LocalDateTime now = LocalDateTime.now();

        this.deviceId = deviceId;
        this.userId = userId;
        this.centerId = centerId;
        this.requestManagerId = requestManagerId;
        this.requestManagerNameSnapshot = requestManagerNameSnapshot;
        this.approvalManagerId = approvalManagerId;
        this.approvalManagerNameSnapshot = approvalManagerNameSnapshot;
        this.plannedStartAt = plannedStartAt;
        this.returnDueAt = returnDueAt;
        this.receivedAt = receivedAt;
        this.returnedAt = returnedAt;
        this.wearingYn = wearingYn;
        this.rentalStatusCd = rentalStatusCd;
        this.approvalStatusCd = approvalStatusCd;
        this.remark = remark;

        this.createdAt = now;
        this.updatedAt = now;
        this.deletedYn = "N";
        this.activeYn = "Y";
    }

    public static DeviceRental create(
            Integer deviceId,
            Integer userId,
            Integer centerId,
            Integer requestManagerId,
            String requestManagerNameSnapshot,
            Integer approvalManagerId,
            String approvalManagerNameSnapshot,
            LocalDateTime plannedStartAt,
            LocalDateTime returnDueAt,
            LocalDateTime receivedAt,
            LocalDateTime returnedAt,
            String wearingYn,
            String rentalStatusCd,
            String approvalStatusCd,
            String remark
    ) {
        return new DeviceRental(
                deviceId,
                userId,
                centerId,
                requestManagerId,
                requestManagerNameSnapshot,
                approvalManagerId,
                approvalManagerNameSnapshot,
                plannedStartAt,
                returnDueAt,
                receivedAt,
                returnedAt,
                wearingYn,
                rentalStatusCd,
                approvalStatusCd,
                remark
        );
    }

    public void update(
            Integer deviceId,
            Integer userId,
            Integer centerId,
            Integer requestManagerId,
            String requestManagerNameSnapshot,
            Integer approvalManagerId,
            String approvalManagerNameSnapshot,
            LocalDateTime plannedStartAt,
            LocalDateTime returnDueAt,
            LocalDateTime receivedAt,
            LocalDateTime returnedAt,
            String wearingYn,
            String rentalStatusCd,
            String approvalStatusCd,
            String remark
    ) {
        if (deviceId != null) {
            this.deviceId = deviceId;
        }

        if (userId != null) {
            this.userId = userId;
        }

        if (centerId != null) {
            this.centerId = centerId;
        }

        if (requestManagerId != null) {
            this.requestManagerId = requestManagerId;
        }

        if (requestManagerNameSnapshot != null) {
            this.requestManagerNameSnapshot = requestManagerNameSnapshot;
        }

        if (approvalManagerId != null) {
            this.approvalManagerId = approvalManagerId;
        }

        if (approvalManagerNameSnapshot != null) {
            this.approvalManagerNameSnapshot = approvalManagerNameSnapshot;
        }

        if (plannedStartAt != null) {
            this.plannedStartAt = plannedStartAt;
        }

        if (returnDueAt != null) {
            this.returnDueAt = returnDueAt;
        }

        if (receivedAt != null) {
            this.receivedAt = receivedAt;
        }

        if (returnedAt != null) {
            this.returnedAt = returnedAt;
        }

        if (wearingYn != null) {
            this.wearingYn = wearingYn;
        }

        if (rentalStatusCd != null) {
            this.rentalStatusCd = rentalStatusCd;
        }

        if (approvalStatusCd != null) {
            this.approvalStatusCd = approvalStatusCd;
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

    public Integer getDeviceId() {
        return deviceId;
    }

    public Integer getUserId() {
        return userId;
    }

    public Integer getCenterId() {
        return centerId;
    }

    public String getRentalStatusCd() {
        return rentalStatusCd;
    }

    public String getApprovalStatusCd() {
        return approvalStatusCd;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public Long getRentalId() {
        return rentalId;
    }
}