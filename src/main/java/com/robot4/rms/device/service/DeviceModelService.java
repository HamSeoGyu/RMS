package com.robot4.rms.device.service;

import com.robot4.rms.device.dto.*;
import com.robot4.rms.device.entity.DeviceModel;
import com.robot4.rms.device.repository.DeviceModelRepository;
import com.robot4.rms.device.repository.DeviceModelVersionItemRow;
import com.robot4.rms.device.repository.DeviceModelVersionRepository;
import com.robot4.rms.device.repository.DeviceRepository;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.robot4.rms.global.util.TextUtils.*;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DeviceModelService {

    private final DeviceModelRepository deviceModelRepository;
    private final DeviceModelVersionRepository deviceModelVersionRepository;
    private final DeviceRepository deviceRepository;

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
                .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_MODEL_NOT_FOUND, "modelId=" + modelId));

        long totalDeviceCount = deviceRepository.countActiveDevicesByModelId(modelId);

        List<DeviceModelVersionItemResponse> versions =
                deviceModelVersionRepository.findVersionsByModelId(modelId)
                        .stream()
                        .map(row -> new DeviceModelVersionItemResponse(
                                row.getModelVersionId(),
                                row.getModelVersion(),
                                row.getModelCode(),
                                row.getManualFileId(),
                                row.getManualFileName(),
                                row.getReleasedAt(),
                                row.getSpecification(),
                                row.getRemark()
                        ))
                        .toList();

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
        String modelName = requireText(request.getModelName(), "모델명은 필수입니다.");

        if (deviceModelRepository.countActiveModelName(modelName, null) > 0) {
            throw new BusinessException(ErrorCode.DEVICE_MODEL_DUPLICATED, "modelName=" + modelName);
        }

        DeviceModel model = DeviceModel.create(
                modelName,
                normalize(request.getManufacturerName()),
                normalize(request.getDeviceTypeCd()),
                normalizeYn(request.getActiveYn(), "Y"),
                normalize(request.getRemark())
        );

        try {
            DeviceModel savedModel = deviceModelRepository.save(model);
            return new DeviceModelCommandResponse(savedModel.getModelId());
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.DEVICE_MODEL_DUPLICATED,
                    "동시 요청으로 인한 중복입니다. modelName=" + modelName);
        }
    }

    @Transactional
    public DeviceModelCommandResponse updateDeviceModel(
            Integer modelId,
            DeviceModelUpdateRequest request
    ) {
        DeviceModel model = deviceModelRepository.findActiveModelById(modelId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_MODEL_NOT_FOUND, "modelId=" + modelId));

        String modelName = normalize(request.getModelName());

        if (modelName != null && !modelName.equals(model.getModelName())) {
            if (deviceModelRepository.countActiveModelName(modelName, modelId) > 0) {
                throw new BusinessException(ErrorCode.DEVICE_MODEL_DUPLICATED, "modelName=" + modelName);
            }
        }

        model.update(
                modelName,
                normalize(request.getManufacturerName()),
                normalize(request.getDeviceTypeCd()),
                normalizeYnNullable(request.getActiveYn()),
                normalize(request.getRemark())
        );

        return new DeviceModelCommandResponse(model.getModelId());
    }

    @Transactional
    public void deleteDeviceModel(Integer modelId) {
        DeviceModel model = deviceModelRepository.findActiveModelById(modelId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_MODEL_NOT_FOUND, "modelId=" + modelId));

        if (deviceModelRepository.countActiveVersionsByModelId(modelId) > 0) {
            throw new BusinessException(ErrorCode.DEVICE_MODEL_DELETE_BLOCKED, "modelId=" + modelId);
        }

        model.delete();
    }
}