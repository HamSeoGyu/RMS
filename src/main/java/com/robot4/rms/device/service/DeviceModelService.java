package com.robot4.rms.device.service;

import com.robot4.rms.device.dto.DeviceModelCommandResponse;
import com.robot4.rms.device.dto.DeviceModelCreateRequest;
import com.robot4.rms.device.dto.DeviceModelDetailResponse;
import com.robot4.rms.device.dto.DeviceModelInfoResponse;
import com.robot4.rms.device.dto.DeviceModelListResponse;
import com.robot4.rms.device.dto.DeviceModelUpdateRequest;
import com.robot4.rms.device.dto.DeviceModelVersionItemResponse;
import com.robot4.rms.device.entity.DeviceModel;
import com.robot4.rms.device.repository.DeviceModelRepository;
import com.robot4.rms.device.repository.DeviceModelVersionRepository;
import com.robot4.rms.device.repository.DeviceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DeviceModelService {

    private final DeviceModelRepository deviceModelRepository;
    private final DeviceModelVersionRepository deviceModelVersionRepository;
    private final DeviceRepository deviceRepository;

    public DeviceModelService(
            DeviceModelRepository deviceModelRepository,
            DeviceModelVersionRepository deviceModelVersionRepository,
            DeviceRepository deviceRepository
    ) {
        this.deviceModelRepository = deviceModelRepository;
        this.deviceModelVersionRepository = deviceModelVersionRepository;
        this.deviceRepository = deviceRepository;
    }

    public Page<DeviceModelListResponse> searchDeviceModels(
            String searchKeyword,
            Pageable pageable
    ) {
        return deviceModelRepository.searchModels(
                normalize(searchKeyword),
                pageable
        );
    }

    public DeviceModelDetailResponse getDeviceModelDetail(Integer modelId) {
        DeviceModelInfoResponse modelInfo = deviceModelRepository.findModelInfo(modelId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 모델입니다. modelId=" + modelId));

        long totalDeviceCount = deviceRepository.countActiveDevicesByModelId(modelId);

        List<DeviceModelVersionItemResponse> versions =
                deviceModelVersionRepository.findVersionsByModelId(modelId);

        return new DeviceModelDetailResponse(
                modelInfo.modelId(),
                modelInfo.modelName(),
                modelInfo.manufacturerName(),
                modelInfo.deviceTypeCd(),
                totalDeviceCount,
                versions
        );
    }

    @Transactional
    public DeviceModelCommandResponse createDeviceModel(DeviceModelCreateRequest request) {
        String modelName = requireText(request.modelName(), "모델명은 필수입니다.");

        if (deviceModelRepository.countActiveModelName(modelName, null) > 0) {
            throw new IllegalArgumentException("이미 존재하는 모델명입니다. modelName=" + modelName);
        }

        DeviceModel model = DeviceModel.create(
                modelName,
                normalize(request.manufacturerName()),
                normalize(request.deviceTypeCd()),
                normalizeYn(request.activeYn(), "Y"),
                normalize(request.remark())
        );

        DeviceModel savedModel = deviceModelRepository.save(model);

        return new DeviceModelCommandResponse(savedModel.getModelId());
    }

    @Transactional
    public DeviceModelCommandResponse updateDeviceModel(
            Integer modelId,
            DeviceModelUpdateRequest request
    ) {
        DeviceModel model = deviceModelRepository.findActiveModelById(modelId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 모델입니다. modelId=" + modelId));

        String modelName = normalize(request.modelName());

        if (modelName != null && !modelName.equals(model.getModelName())) {
            if (deviceModelRepository.countActiveModelName(modelName, modelId) > 0) {
                throw new IllegalArgumentException("이미 존재하는 모델명입니다. modelName=" + modelName);
            }
        }

        model.update(
                modelName,
                normalize(request.manufacturerName()),
                normalize(request.deviceTypeCd()),
                normalizeYnNullable(request.activeYn()),
                normalize(request.remark())
        );

        return new DeviceModelCommandResponse(model.getModelId());
    }

    @Transactional
    public void deleteDeviceModel(Integer modelId) {
        DeviceModel model = deviceModelRepository.findActiveModelById(modelId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 모델입니다. modelId=" + modelId));

        if (deviceModelRepository.countActiveVersionsByModelId(modelId) > 0) {
            throw new IllegalArgumentException("하위 모델 버전이 존재하여 모델을 삭제할 수 없습니다. modelId=" + modelId);
        }

        model.delete();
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