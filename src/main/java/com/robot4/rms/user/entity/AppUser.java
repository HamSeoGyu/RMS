package com.robot4.rms.user.entity;

import com.robot4.rms.global.entity.BaseEntity;
import com.robot4.rms.user.dto.UserCreateRequest;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_user")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AppUser extends BaseEntity {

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

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn;

    public static AppUser of(
            UserCreateRequest request,
            String userName,
            String userPhone,
            String remark
    ) {
        AppUser user = new AppUser();

        user.userName = userName;
        user.userPhone = userPhone;
        user.birthDate = request.getBirthDate();
        user.gender = request.getGender();
        user.address = request.getAddress();
        user.addressDetail = request.getAddressDetail();
        user.zipCode = request.getZipCode();
        user.joinedAt = request.getJoinedAt() == null ? LocalDateTime.now() : request.getJoinedAt();
        user.remark = remark;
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
        if (userName != null) { this.userName = userName; }
        if (userPhone != null) { this.userPhone = userPhone; }
        if (birthDate != null) { this.birthDate = birthDate; }
        if (gender != null) { this.gender = gender; }
        if (address != null) { this.address = address; }
        if (addressDetail != null) { this.addressDetail = addressDetail; }
        if (zipCode != null) { this.zipCode = zipCode; }
        if (joinedAt != null) { this.joinedAt = joinedAt; }
        if (remark != null) { this.remark = remark; }
    }

    public void updateActivation(String activeYn) {
        this.activeYn = activeYn;
    }

    public void delete() {
        LocalDateTime now = LocalDateTime.now();
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = now;
    }
}