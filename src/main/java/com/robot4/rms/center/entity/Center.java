package com.robot4.rms.center.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "center")
public class Center {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "center_id")
    private Integer centerId;

    @Column(name = "rental_company_id", nullable = false)
    private Integer rentalCompanyId;

    @Column(name = "center_name", nullable = false, length = 100)
    private String centerName;

    @Column(name = "center_type_cd", length = 30)
    private String centerTypeCd;

    @Column(name = "headquarters_yn", nullable = false, length = 1)
    private String headquartersYn;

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

    protected Center() {
    }

    public Integer getCenterId() {
        return centerId;
    }

    public String getCenterName() {
        return centerName;
    }
}
