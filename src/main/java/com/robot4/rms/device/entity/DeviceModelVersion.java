package com.robot4.rms.device.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_model_version")
public class DeviceModelVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "model_version_id")
    private Integer modelVersionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false)
    private DeviceModel model;

    @Column(name = "manual_file_id")
    private Long manualFileId;

    @Column(name = "model_version", nullable = false, length = 30)
    private String modelVersion;

    @Column(name = "model_code", length = 50)
    private String modelCode;

    @Column(name = "specification", columnDefinition = "TEXT")
    private String specification;

    @Column(name = "released_at")
    private LocalDateTime releasedAt;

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

    protected DeviceModelVersion() {
    }

    public Integer getModelVersionId() {
        return modelVersionId;
    }

    public DeviceModel getModel() {
        return model;
    }
}
