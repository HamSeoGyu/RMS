package com.robot4.rms.rental.entity;

import com.robot4.rms.global.entity.BaseEntity;
import com.robot4.rms.rental.dto.RentalCreateRequest;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_rental")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeviceRental extends BaseEntity {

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

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn;

    public static DeviceRental of(
            RentalCreateRequest request,
            String wearingYn,
            String rentalStatusCd
    ) {
        DeviceRental rental = new DeviceRental();

        rental.deviceId = request.getDeviceId();
        rental.userId = request.getUserId();
        rental.centerId = request.getCenterId();
        rental.requestManagerId = request.getRequestManagerId();
        rental.requestManagerNameSnapshot = request.getRequestManagerNameSnapshot();
        rental.approvalManagerId = request.getApprovalManagerId();
        rental.approvalManagerNameSnapshot = request.getApprovalManagerNameSnapshot();
        rental.plannedStartAt = request.getPlannedStartAt();
        rental.returnDueAt = request.getReturnDueAt();
        rental.receivedAt = request.getReceivedAt();
        rental.returnedAt = request.getReturnedAt();
        rental.wearingYn = wearingYn;
        rental.rentalStatusCd = rentalStatusCd;
        rental.approvalStatusCd = request.getApprovalStatusCd();
        rental.remark = request.getRemark();
        rental.deletedYn = "N";
        rental.activeYn = "Y";

        return rental;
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
        if (deviceId != null) { this.deviceId = deviceId; }
        if (userId != null) { this.userId = userId; }
        if (centerId != null) { this.centerId = centerId; }
        if (requestManagerId != null) { this.requestManagerId = requestManagerId; }
        if (requestManagerNameSnapshot != null) { this.requestManagerNameSnapshot = requestManagerNameSnapshot; }
        if (approvalManagerId != null) { this.approvalManagerId = approvalManagerId; }
        if (approvalManagerNameSnapshot != null) { this.approvalManagerNameSnapshot = approvalManagerNameSnapshot; }
        if (plannedStartAt != null) { this.plannedStartAt = plannedStartAt; }
        if (returnDueAt != null) { this.returnDueAt = returnDueAt; }
        if (receivedAt != null) { this.receivedAt = receivedAt; }
        if (returnedAt != null) { this.returnedAt = returnedAt; }
        if (wearingYn != null) { this.wearingYn = wearingYn; }
        if (rentalStatusCd != null) { this.rentalStatusCd = rentalStatusCd; }
        if (approvalStatusCd != null) { this.approvalStatusCd = approvalStatusCd; }
        if (remark != null) { this.remark = remark; }
    }

    public void delete() {
        LocalDateTime now = LocalDateTime.now();
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = now;
    }
}