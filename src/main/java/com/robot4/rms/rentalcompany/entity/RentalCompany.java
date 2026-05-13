package com.robot4.rms.rentalcompany.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "rental_company")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class RentalCompany {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rental_company_id")
    private Integer rentalCompanyId;

    @Column(name = "management_company_id", nullable = false)
    private Integer managementCompanyId; // 관리업체 ID (외래키 역할)

    @Column(name = "company_name", length = 100, nullable = false)
    private String companyName;

    @Column(name = "business_registration_no", length = 30)
    private String businessRegistrationNo;

    @Column(name = "representative_phone", length = 30)
    private String representativePhone;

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

    // 정보 수정 로직
    public void updateInfo(String companyName, String businessRegistrationNo, String representativePhone,
                           String address, String addressDetail, String zipCode, String remark) {
        if (companyName != null) this.companyName = companyName;
        if (businessRegistrationNo != null) this.businessRegistrationNo = businessRegistrationNo;
        if (representativePhone != null) this.representativePhone = representativePhone;
        if (address != null) this.address = address;
        if (addressDetail != null) this.addressDetail = addressDetail;
        if (zipCode != null) this.zipCode = zipCode;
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