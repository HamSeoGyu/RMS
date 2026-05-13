package com.robot4.rms.device.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_model")
public class DeviceModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "model_id")
    private Integer modelId;

    @Column(name = "model_name", nullable = false, length = 100)
    private String modelName;

    @Column(name = "manufacturer_name", length = 100)
    private String manufacturerName;

    @Column(name = "device_type_cd", length = 30)
    private String deviceTypeCd;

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

    protected DeviceModel() {
    }

    public Integer getModelId() {
        return modelId;
    }

    public String getModelName() {
        return modelName;
    }

    public static DeviceModel create(
            String modelName,
            String manufacturerName,
            String deviceTypeCd,
            String activeYn,
            String remark
    ) {
        DeviceModel model = new DeviceModel();

        LocalDateTime now = LocalDateTime.now();

        model.modelName = modelName;
        model.manufacturerName = manufacturerName;
        model.deviceTypeCd = deviceTypeCd;
        model.activeYn = activeYn == null ? "Y" : activeYn;
        model.remark = remark;
        model.createdAt = now;
        model.updatedAt = now;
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

        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}
