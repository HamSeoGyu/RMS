package com.robot4.rms.asrequest.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "as_request")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AsRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "as_id")
    private Long asId;

    @Column(name = "device_id", nullable = false)
    private Integer deviceId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "center_id", nullable = false)
    private Integer centerId;

    @Column(name = "check_manager_id")
    private Integer checkManagerId;

    @Column(name = "check_manager_name_snapshot", length = 50)
    private String checkManagerNameSnapshot;

    @Column(name = "repair_manager_id")
    private Integer repairManagerId;

    @Column(name = "repair_manager_name_snapshot", length = 50)
    private String repairManagerNameSnapshot;

    @Column(name = "request_type_cd", length = 30)
    private String requestTypeCd;

    @Column(name = "request_status_cd", nullable = false, length = 30)
    private String requestStatusCd;

    @Column(name = "received_at", nullable = false)
    private LocalDateTime receivedAt;

    @Column(name = "checked_at")
    private LocalDateTime checkedAt;

    @Column(name = "picked_up_at")
    private LocalDateTime pickedUpAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "sent_to_management_company_at")
    private LocalDateTime sentToManagementCompanyAt;

    @Column(name = "reshipped_at")
    private LocalDateTime reshippedAt;

    @Column(name = "symptom", length = 100)
    private String symptom;

    @Column(name = "request_detail", columnDefinition = "TEXT")
    private String requestDetail;

    @Column(name = "process_result_detail", columnDefinition = "TEXT")
    private String processResultDetail;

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

    public static AsRequest create(
            Integer deviceId,
            Integer userId,
            Integer centerId,
            Integer checkManagerId,
            String checkManagerNameSnapshot,
            Integer repairManagerId,
            String repairManagerNameSnapshot,
            String requestTypeCd,
            String requestStatusCd,
            LocalDateTime receivedAt,
            LocalDateTime checkedAt,
            LocalDateTime pickedUpAt,
            LocalDateTime completedAt,
            LocalDateTime sentToManagementCompanyAt,
            LocalDateTime reshippedAt,
            String symptom,
            String requestDetail,
            String processResultDetail,
            String remark
    ) {
        AsRequest asRequest = new AsRequest();

        LocalDateTime now = LocalDateTime.now();

        asRequest.deviceId = deviceId;
        asRequest.userId = userId;
        asRequest.centerId = centerId;
        asRequest.checkManagerId = checkManagerId;
        asRequest.checkManagerNameSnapshot = checkManagerNameSnapshot;
        asRequest.repairManagerId = repairManagerId;
        asRequest.repairManagerNameSnapshot = repairManagerNameSnapshot;
        asRequest.requestTypeCd = requestTypeCd;
        asRequest.requestStatusCd = requestStatusCd == null ? "REQUESTED" : requestStatusCd;
        asRequest.receivedAt = receivedAt == null ? now : receivedAt;
        asRequest.checkedAt = checkedAt;
        asRequest.pickedUpAt = pickedUpAt;
        asRequest.completedAt = completedAt;
        asRequest.sentToManagementCompanyAt = sentToManagementCompanyAt;
        asRequest.reshippedAt = reshippedAt;
        asRequest.symptom = symptom;
        asRequest.requestDetail = requestDetail;
        asRequest.processResultDetail = processResultDetail;
        asRequest.remark = remark;
        asRequest.createdAt = now;
        asRequest.updatedAt = now;
        asRequest.deletedYn = "N";
        asRequest.activeYn = "Y";

        return asRequest;
    }

    public void update(
            Integer deviceId,
            Integer userId,
            Integer centerId,
            Integer checkManagerId,
            String checkManagerNameSnapshot,
            Integer repairManagerId,
            String repairManagerNameSnapshot,
            String requestTypeCd,
            String requestStatusCd,
            LocalDateTime receivedAt,
            LocalDateTime checkedAt,
            LocalDateTime pickedUpAt,
            LocalDateTime completedAt,
            LocalDateTime sentToManagementCompanyAt,
            LocalDateTime reshippedAt,
            String symptom,
            String requestDetail,
            String processResultDetail,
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

        if (checkManagerId != null) {
            this.checkManagerId = checkManagerId;
        }

        if (checkManagerNameSnapshot != null) {
            this.checkManagerNameSnapshot = checkManagerNameSnapshot;
        }

        if (repairManagerId != null) {
            this.repairManagerId = repairManagerId;
        }

        if (repairManagerNameSnapshot != null) {
            this.repairManagerNameSnapshot = repairManagerNameSnapshot;
        }

        if (requestTypeCd != null) {
            this.requestTypeCd = requestTypeCd;
        }

        if (requestStatusCd != null) {
            this.requestStatusCd = requestStatusCd;
        }

        if (receivedAt != null) {
            this.receivedAt = receivedAt;
        }

        if (checkedAt != null) {
            this.checkedAt = checkedAt;
        }

        if (pickedUpAt != null) {
            this.pickedUpAt = pickedUpAt;
        }

        if (completedAt != null) {
            this.completedAt = completedAt;
        }

        if (sentToManagementCompanyAt != null) {
            this.sentToManagementCompanyAt = sentToManagementCompanyAt;
        }

        if (reshippedAt != null) {
            this.reshippedAt = reshippedAt;
        }

        if (symptom != null) {
            this.symptom = symptom;
        }

        if (requestDetail != null) {
            this.requestDetail = requestDetail;
        }

        if (processResultDetail != null) {
            this.processResultDetail = processResultDetail;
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
}