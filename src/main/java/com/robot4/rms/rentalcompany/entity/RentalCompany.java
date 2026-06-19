package com.robot4.rms.rentalcompany.entity;

import com.robot4.rms.rentalcompany.dto.RentalCompanyUpdateRequest;
import com.robot4.rms.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "rental_company")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class RentalCompany extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rental_company_id")
    private Integer rentalCompanyId;

    @Column(name = "management_company_id", nullable = false)
    private Integer managementCompanyId;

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

    @Column(name = "deleted_yn", length = 1)
    @Builder.Default
    private String deletedYn = "N";

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", length = 1)
    @Builder.Default
    private String activeYn = "Y";

    public void updateInfo(RentalCompanyUpdateRequest request, String normalizedActiveYn) {
        if (request.companyName() != null) this.companyName = request.companyName();
        if (request.businessRegistrationNo() != null) this.businessRegistrationNo = request.businessRegistrationNo();
        if (request.representativePhone() != null) this.representativePhone = request.representativePhone();
        if (request.address() != null) this.address = request.address();
        if (request.addressDetail() != null) this.addressDetail = request.addressDetail();
        if (request.zipCode() != null) this.zipCode = request.zipCode();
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