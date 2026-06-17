package com.robot4.rms.device.entity;

import com.robot4.rms.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_model")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeviceModel extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "model_id")
    private Integer modelId;

    @Column(name = "model_name", nullable = false, length = 100, unique = true)
    private String modelName;

    @Column(name = "manufacturer_name", length = 100)
    private String manufacturerName;

    @Column(name = "device_type_cd", length = 30)
    private String deviceTypeCd;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn;

    public static DeviceModel create(
            String modelName,
            String manufacturerName,
            String deviceTypeCd,
            String activeYn,
            String remark
    ) {
        DeviceModel model = new DeviceModel();

        model.modelName = modelName;
        model.manufacturerName = manufacturerName;
        model.deviceTypeCd = deviceTypeCd;
        model.activeYn = activeYn == null ? "Y" : activeYn;
        model.remark = remark;
        model.deletedYn = "N";

        return model;
    }

    public void update(
            String modelName,
            String manufacturerName,
            String deviceTypeCd,
            String activeYn,
            String remark
    ) {
        if (modelName != null) {
            this.modelName = modelName;
        }

        if (manufacturerName != null) {
            this.manufacturerName = manufacturerName;
        }

        if (deviceTypeCd != null) {
            this.deviceTypeCd = deviceTypeCd;
        }

        if (activeYn != null) {
            this.activeYn = activeYn;
        }

        if (remark != null) {
            this.remark = remark;
        }
    }

    public void delete() {
        LocalDateTime now = LocalDateTime.now();
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = now;
    }
}
