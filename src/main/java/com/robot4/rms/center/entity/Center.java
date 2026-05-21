package com.robot4.rms.center.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "center")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Center {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "center_id")
    private Integer centerId;

    @Column(name = "rental_company_id")
    private Integer rentalCompanyId;

    @Column(name = "center_name", length = 100, nullable = false)
    private String centerName;

    @Column(name = "center_type_cd", length = 30)
    private String centerTypeCd;

    @Column(name = "headquarters_yn", length = 1)
    @Builder.Default
    private String headquartersYn = "N";

    @Column(name = "representative_phone", length = 30)
    private String representativePhone;

    @Column(name = "representative_fax", length = 30)
    private String representativeFax;

    @Column(name = "center_head_name", length = 50)
    private String centerHeadName;

    @Column(name = "address", length = 200)
    private String address;

    @Column(name = "address_detail", length = 150)
    private String addressDetail;

    @Column(name = "zip_code", length = 10)
    private String zipCode;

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

    // 데이터 수정
    public void updateInfo(String centerName, String centerTypeCd, String headquartersYn,
                           String representativePhone, String representativeFax,
                           String centerHeadName,
                           String address, String addressDetail,
                           String zipCode, String remark) {
        if(centerName != null) this.centerName = centerName;
        if(centerTypeCd != null) this.centerTypeCd = centerTypeCd;
        if(headquartersYn != null) this.headquartersYn = headquartersYn;
        if(representativePhone != null) this.representativePhone = representativePhone;
        if(representativeFax != null) this.representativeFax = representativeFax;
        if(centerHeadName != null) this.centerHeadName = centerHeadName;
        if(address != null) this.address = address;
        if(addressDetail != null) this.addressDetail = addressDetail;
        if(zipCode != null) this.zipCode = zipCode;
        if(remark != null) this.remark = remark;
    }

    // 논리 삭제
    public void markAsDeleted() {
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = LocalDateTime.now();
    }

    // 활성/비활성 변경
    public void updateActivation(String activeYn) {
        this.activeYn = activeYn;
    }
}