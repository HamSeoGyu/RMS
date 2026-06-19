package com.robot4.rms.managementcompanymanager.entity;

import com.robot4.rms.managementcompanymanager.dto.ManagementCompanyManagerUpdateRequest;
import com.robot4.rms.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "management_company_manager")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class ManagementCompanyManager extends BaseEntity {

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

    @Column(name = "deleted_yn", length = 1)
    @Builder.Default
    private String deletedYn = "N";

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", length = 1)
    @Builder.Default
    private String activeYn = "Y";

    public void updateInfo(ManagementCompanyManagerUpdateRequest request, String normalizedActiveYn) {
        if (request.managerName() != null) this.managerName = request.managerName();
        if (request.managerRole() != null) this.managerRole = request.managerRole();
        if (request.managerPhone() != null) this.managerPhone = request.managerPhone();
        if (request.managerEmail() != null) this.managerEmail = request.managerEmail();
        if (request.sortOrder() != null) this.sortOrder = request.sortOrder();
        if (normalizedActiveYn != null) this.activeYn = normalizedActiveYn;
        if (request.remark() != null) this.remark = request.remark();
    }

    public void deleteEntity() {
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = LocalDateTime.now();
    }

    public void changeActivation(String activeYn) {
        if (activeYn != null) this.activeYn = activeYn;
    }
}