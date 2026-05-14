package com.robot4.rms.device.service;

import com.robot4.rms.device.dto.DeviceModelVersionCommandResponse;
import com.robot4.rms.device.dto.DeviceModelVersionCreateRequest;
import com.robot4.rms.device.dto.DeviceModelVersionListResponse;
import com.robot4.rms.device.dto.DeviceModelVersionUpdateRequest;
import com.robot4.rms.device.entity.DeviceModel;
import com.robot4.rms.device.entity.DeviceModelVersion;
import com.robot4.rms.device.repository.DeviceModelRepository;
import com.robot4.rms.device.repository.DeviceModelVersionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DeviceModelVersionService {

    private final DeviceModelRepository deviceModelRepository;
    private final DeviceModelVersionRepository deviceModelVersionRepository;

    public DeviceModelVersionService(
            DeviceModelRepository deviceModelRepository,
            DeviceModelVersionRepository deviceModelVersionRepository
    ) {
        this.deviceModelRepository = deviceModelRepository;
        this.deviceModelVersionRepository = deviceModelVersionRepository;
    }

    public Page<DeviceModelVersionListResponse> searchDeviceModelVersions(
            Integer modelId,
            String searchKeyword,
            Pageable pageable
    ) {
        return deviceModelVersionRepository.searchModelVersions(
                modelId,
                normalize(searchKeyword),
                pageable
        );
    }

    public DeviceModelVersionListResponse getDeviceModelVersionDetail(Integer modelVersionId) {
        return deviceModelVersionRepository.findVersionDetailResponse(modelVersionId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 모델 버전입니다. modelVersionId=" + modelVersionId));
    }

    @Transactional
    public DeviceModelVersionCommandResponse createDeviceModelVersion(
            DeviceModelVersionCreateRequest request
    ) {
        DeviceModel model = deviceModelRepository.findActiveModelById(request.modelId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 모델입니다. modelId=" + request.modelId()));

        String modelVersion = requireText(request.modelVersion(), "모델 버전은 필수입니다.");

        if (deviceModelVersionRepository.countActiveModelVersion(
                request.modelId(),
                modelVersion,
                null
        ) > 0) {
            throw new IllegalArgumentException(
                    "이미 존재하는 모델 버전입니다. modelId=" + request.modelId() + ", modelVersion=" + modelVersion
            );
        }

        DeviceModelVersion version = DeviceModelVersion.create(
                model,
                request.manualFileId(),
                modelVersion,
                normalize(request.modelCode()),
                normalize(request.specification()),
                request.releasedAt(),
                normalizeYn(request.activeYn(), "Y"),
                normalize(request.remark())
        );

        DeviceModelVersion savedVersion = deviceModelVersionRepository.save(version);

        return new DeviceModelVersionCommandResponse(savedVersion.getModelVersionId());
    }

    @Transactional
    public DeviceModelVersionCommandResponse updateDeviceModelVersion(
            Integer modelVersionId,
            DeviceModelVersionUpdateRequest request
    ) {
        DeviceModelVersion version = deviceModelVersionRepository.findActiveVersionById(modelVersionId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 모델 버전입니다. modelVersionId=" + modelVersionId));

        String modelVersion = normalize(request.modelVersion());

        if (modelVersion != null && !modelVersion.equals(version.getModelVersion())) {
            Integer modelId = version.getModel().getModelId();

            if (deviceModelVersionRepository.countActiveModelVersion(
                    modelId,
                    modelVersion,
                    modelVersionId
            ) > 0) {
                throw new IllegalArgumentException(
                        "이미 존재하는 모델 버전입니다. modelId=" + modelId + ", modelVersion=" + modelVersion
                );
            }
        }

        version.update(
                request.manualFileId(),
                modelVersion,
                normalize(request.modelCode()),
                normalize(request.specification()),
                request.releasedAt(),
                normalizeYnNullable(request.activeYn()),
                normalize(request.remark())
        );

        return new DeviceModelVersionCommandResponse(version.getModelVersionId());
    }

    @Transactional
    public void deleteDeviceModelVersion(Integer modelVersionId) {
        DeviceModelVersion version = deviceModelVersionRepository.findActiveVersionById(modelVersionId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 모델 버전입니다. modelVersionId=" + modelVersionId));

        if (deviceModelVersionRepository.countActiveDevicesByModelVersionId(modelVersionId) > 0) {
            throw new IllegalArgumentException(
                    "해당 모델 버전을 사용하는 디바이스가 존재하여 삭제할 수 없습니다. modelVersionId=" + modelVersionId
            );
        }

        version.delete();
    }

    private String requireText(String value, String message) {
        String normalized = normalize(value);

        if (normalized == null) {
            throw new IllegalArgumentException(message);
        }

        return normalized;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private String normalizeYn(String value, String defaultValue) {
        String normalized = normalize(value);

        if (normalized == null) {
            return defaultValue;
        }

        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new IllegalArgumentException("activeYn은 Y 또는 N만 사용할 수 있습니다.");
        }

        return normalized;
    }

    private String normalizeYnNullable(String value) {
        String normalized = normalize(value);

        if (normalized == null) {
            return null;
        }

        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new IllegalArgumentException("activeYn은 Y 또는 N만 사용할 수 있습니다.");
        }

        return normalized;
    }
}