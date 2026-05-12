package com.robot4.rms.asrequest.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "as_request")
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

    protected AsRequest() {
    }

    public Long getAsId() {
        return asId;
    }
}