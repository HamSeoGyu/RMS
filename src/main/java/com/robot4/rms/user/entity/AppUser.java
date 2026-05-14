package com.robot4.rms.user.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "user_name", nullable = false, length = 50)
    private String userName;

    @Column(name = "user_phone", nullable = false, length = 30)
    private String userPhone;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "gender", length = 10)
    private String gender;

    @Column(name = "address", length = 200)
    private String address;

    @Column(name = "address_detail", length = 150)
    private String addressDetail;

    @Column(name = "zip_code", length = 10)
    private String zipCode;

    @Column(name = "joined_at")
    private LocalDateTime joinedAt;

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

    protected AppUser() {
    }

    public static AppUser create(
            String userName,
            String userPhone,
            LocalDate birthDate,
            String gender,
            String address,
            String addressDetail,
            String zipCode,
            LocalDateTime joinedAt,
            String remark
    ) {
        AppUser user = new AppUser();

        LocalDateTime now = LocalDateTime.now();

        user.userName = userName;
        user.userPhone = userPhone;
        user.birthDate = birthDate;
        user.gender = gender;
        user.address = address;
        user.addressDetail = addressDetail;
        user.zipCode = zipCode;
        user.joinedAt = joinedAt == null ? now : joinedAt;
        user.remark = remark;
        user.createdAt = now;
        user.updatedAt = now;
        user.deletedYn = "N";
        user.activeYn = "Y";

        return user;
    }

    public void update(
            String userName,
            String userPhone,
            LocalDate birthDate,
            String gender,
            String address,
            String addressDetail,
            String zipCode,
            LocalDateTime joinedAt,
            String remark
    ) {
        if (userName != null) {
            this.userName = userName;
        }

        if (userPhone != null) {
            this.userPhone = userPhone;
        }

        if (birthDate != null) {
            this.birthDate = birthDate;
        }

        if (gender != null) {
            this.gender = gender;
        }

        if (address != null) {
            this.address = address;
        }

        if (addressDetail != null) {
            this.addressDetail = addressDetail;
        }

        if (zipCode != null) {
            this.zipCode = zipCode;
        }

        if (joinedAt != null) {
            this.joinedAt = joinedAt;
        }

        if (remark != null) {
            this.remark = remark;
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void updateActivation(String activeYn) {
        this.activeYn = activeYn;
        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getGender() {
        return gender;
    }

    public String getAddress() {
        return address;
    }

    public String getAddressDetail() {
        return addressDetail;
    }

    public String getZipCode() {
        return zipCode;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public String getRemark() {
        return remark;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getDeletedYn() {
        return deletedYn;
    }

    public String getActiveYn() {
        return activeYn;
    }
}