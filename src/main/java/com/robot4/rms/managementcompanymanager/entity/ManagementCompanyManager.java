package com.robot4.rms.managementcompanymanager.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "management_company_manager")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class ManagementCompanyManager {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "manager_id")
    private Integer managerId;

    @Column(name = "management_company_id", nullable = false)
    private Integer managementCompanyId;

    @Column(name = "manager_name", length = 50, nullable = false)
    private String managerName;

    @Column(name = "manager_role", length = 30)
    private String managerRole;

    @Column(name = "manager_phone", length = 30)
    private String managerPhone;

    @Column(name = "manager_email", length = 100)
    private String managerEmail;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_yn", length = 1)
    @Builder.Default
    private String deletedYn = "N";

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", length = 1)
    @Builder.Default
    private String activeYn = "Y";

    // 정보 수정 로직
    public void updateInfo(String managerName, String managerRole, String managerPhone,
                           String managerEmail, Integer sortOrder, String remark) {
        if (managerName != null) this.managerName = managerName;
        if (managerRole != null) this.managerRole = managerRole;
        if (managerPhone != null) this.managerPhone = managerPhone;
        if (managerEmail != null) this.managerEmail = managerEmail;
        if (sortOrder != null) this.sortOrder = sortOrder;
        if (remark != null) this.remark = remark;
    }

    // 논리 삭제 로직
    public void markAsDeleted() {
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = LocalDateTime.now();
    }

    // 활성 상태 변경 로직
    public void updateActivation(String activeYn) {
        this.activeYn = activeYn;
    }
}