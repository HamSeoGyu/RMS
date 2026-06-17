package com.robot4.rms.device.service;

import com.robot4.rms.device.dto.DeviceModelVersionCommandResponse;
import com.robot4.rms.device.dto.DeviceModelVersionCreateRequest;
import com.robot4.rms.device.dto.DeviceModelVersionListResponse;
import com.robot4.rms.device.dto.DeviceModelVersionUpdateRequest;
import com.robot4.rms.device.entity.DeviceModel;
import com.robot4.rms.device.entity.DeviceModelVersion;
import com.robot4.rms.device.repository.DeviceModelRepository;
import com.robot4.rms.device.repository.DeviceModelVersionRepository;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.robot4.rms.global.util.TextUtils.*;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DeviceModelVersionService {

    private final DeviceModelRepository deviceModelRepository;
    private final DeviceModelVersionRepository deviceModelVersionRepository;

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
                .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_MODEL_VERSION_NOT_FOUND, "modelVersionId=" + modelVersionId));
    }

    @Transactional
    public DeviceModelVersionCommandResponse createDeviceModelVersion(
            DeviceModelVersionCreateRequest request
    ) {
        DeviceModel model = deviceModelRepository.findActiveModelById(request.modelId())
                .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_MODEL_NOT_FOUND, "modelId=" + request.modelId()));

        String modelVersion = requireText(request.modelVersion(), "모델 버전은 필수입니다.");

        if (deviceModelVersionRepository.countActiveModelVersion(
                request.modelId(),
                modelVersion,
                null
        ) > 0) {
            throw new BusinessException(
                    ErrorCode.DEVICE_MODEL_VERSION_DUPLICATED,
                    "modelId=" + request.modelId() + ", modelVersion=" + modelVersion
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

        try {
            DeviceModelVersion savedVersion = deviceModelVersionRepository.save(version);
            return new DeviceModelVersionCommandResponse(savedVersion.getModelVersionId());
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.DEVICE_MODEL_VERSION_DUPLICATED,
                    "동시 요청으로 인한 중복입니다. modelId=" + request.modelId() + ", modelVersion=" + modelVersion);
        }
    }

    @Transactional
    public DeviceModelVersionCommandResponse updateDeviceModelVersion(
            Integer modelVersionId,
            DeviceModelVersionUpdateRequest request
    ) {
        DeviceModelVersion version = deviceModelVersionRepository.findActiveVersionById(modelVersionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_MODEL_VERSION_NOT_FOUND, "modelVersionId=" + modelVersionId));

        String modelVersion = normalize(request.modelVersion());

        if (modelVersion != null && !modelVersion.equals(version.getModelVersion())) {
            Integer modelId = version.getModel().getModelId();

            if (deviceModelVersionRepository.countActiveModelVersion(
                    modelId,
                    modelVersion,
                    modelVersionId
            ) > 0) {
                throw new BusinessException(
                        ErrorCode.DEVICE_MODEL_VERSION_DUPLICATED,
                        "modelId=" + modelId + ", modelVersion=" + modelVersion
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
                .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_MODEL_VERSION_NOT_FOUND, "modelVersionId=" + modelVersionId));

        if (deviceModelVersionRepository.countActiveDevicesByModelVersionId(modelVersionId) > 0) {
            throw new BusinessException(
                    ErrorCode.DEVICE_MODEL_VERSION_DELETE_BLOCKED,
                    "modelVersionId=" + modelVersionId
            );
        }

        version.delete();
    }
}