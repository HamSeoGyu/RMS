package com.robot4.rms.centermanager.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "center_manager")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class CenterManager {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "manager_id")
    private Integer managerId;

    @Column(name = "center_id", nullable = false)
    private Integer centerId; // 외래키: 특정 센터에 소속됨

    @Column(name = "manager_name", length = 50, nullable = false)
    private String managerName;

    @Column(name = "manager_role", length = 30)
    private String managerRole;

    @Column(name = "manager_type_cd", length = 30)
    private String managerTypeCd;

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

    @Column(name = "active_yn", length = 1)
    @Builder.Default
    private String activeYn = "Y";

    public void updateInfo(String managerName, String managerRole, String managerTypeCd,
                           String managerPhone, String managerEmail,
                           Integer sortOrder, String remark) {
        if (managerName != null) this.managerName = managerName;
        if (managerRole != null) this.managerRole = managerRole;
        if (managerTypeCd != null) this.managerTypeCd = managerTypeCd;
        if (managerPhone != null) this.managerPhone = managerPhone;
        if (managerEmail != null) this.managerEmail = managerEmail;
        if (sortOrder != null) this.sortOrder = sortOrder;
        if (remark != null) this.remark = remark;
    }

    public void changeManagerType(String managerTypeCd) {
        this.managerTypeCd = managerTypeCd;
    }

    public void markAsDeleted() {
        this.deletedYn = "Y";
        this.activeYn = "N";
    }

    public void updateActivation(String activeYn) {
        this.activeYn = activeYn;
    }
}
