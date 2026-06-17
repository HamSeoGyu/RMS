package com.robot4.rms.device.entity;

import com.robot4.rms.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "device_model_version",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_device_model_version",
                columnNames = {"model_id", "model_version"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeviceModelVersion extends BaseEntity {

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

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn;

    public static DeviceModelVersion create(
            DeviceModel model,
            Long manualFileId,
            String modelVersion,
            String modelCode,
            String specification,
            LocalDateTime releasedAt,
            String activeYn,
            String remark
    ) {
        DeviceModelVersion version = new DeviceModelVersion();

        version.model = model;
        version.manualFileId = manualFileId;
        version.modelVersion = modelVersion;
        version.modelCode = modelCode;
        version.specification = specification;
        version.releasedAt = releasedAt;
        version.activeYn = activeYn == null ? "Y" : activeYn;
        version.remark = remark;
        version.deletedYn = "N";

        return version;
    }

    public void update(
            Long manualFileId,
            String modelVersion,
            String modelCode,
            String specification,
            LocalDateTime releasedAt,
            String activeYn,
            String remark
    ) {
        if (manualFileId != null) {
            this.manualFileId = manualFileId;
        }

        if (modelVersion != null) {
            this.modelVersion = modelVersion;
        }

        if (modelCode != null) {
            this.modelCode = modelCode;
        }

        if (specification != null) {
            this.specification = specification;
        }

        if (releasedAt != null) {
            this.releasedAt = releasedAt;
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