package com.robot4.rms.device.service;

import com.robot4.rms.asrequest.dto.AsHistoryResponse;
import com.robot4.rms.asrequest.repository.AsHistoryRow;
import com.robot4.rms.asrequest.repository.AsRequestRepository;
import com.robot4.rms.center.entity.Center;
import com.robot4.rms.center.repository.CenterRepository;
import com.robot4.rms.device.dto.DeviceCenterCountResponse;
import com.robot4.rms.device.dto.DeviceCommandResponse;
import com.robot4.rms.device.dto.DeviceCountResponse;
import com.robot4.rms.device.dto.DeviceCreateRequest;
import com.robot4.rms.device.dto.DeviceListResponse;
import com.robot4.rms.device.dto.DeviceModelDetailResponse;
import com.robot4.rms.device.dto.DeviceModelInfoResponse;
import com.robot4.rms.device.dto.DeviceModelVersionItemResponse;
import com.robot4.rms.device.dto.DeviceSearchCondition;
import com.robot4.rms.device.dto.DeviceStatusCountResponse;
import com.robot4.rms.device.dto.DeviceUpdateRequest;
import com.robot4.rms.device.entity.Device;
import com.robot4.rms.device.entity.DeviceModelVersion;
import com.robot4.rms.device.repository.DeviceCountRow;
import com.robot4.rms.device.repository.DeviceModelRepository;
import com.robot4.rms.device.repository.DeviceModelVersionRepository;
import com.robot4.rms.device.repository.DeviceRepository;
import com.robot4.rms.device.repository.DeviceStatusCountRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.robot4.rms.device.dto.DeviceDetailResponse;
import com.robot4.rms.device.repository.DeviceDetailRow;
import java.util.ArrayList;
import java.util.List;
import com.robot4.rms.device.dto.DeviceModelCommandResponse;
import com.robot4.rms.device.dto.DeviceModelCreateRequest;
import com.robot4.rms.device.dto.DeviceModelListResponse;
import com.robot4.rms.device.dto.DeviceModelUpdateRequest;
import com.robot4.rms.device.entity.DeviceModel;
import com.robot4.rms.device.dto.DeviceModelVersionCommandResponse;
import com.robot4.rms.device.dto.DeviceModelVersionCreateRequest;
import com.robot4.rms.device.dto.DeviceModelVersionListResponse;
import com.robot4.rms.device.dto.DeviceModelVersionUpdateRequest;
import com.robot4.rms.device.entity.DeviceModel;

@Service
@Transactional(readOnly = true)
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceModelRepository deviceModelRepository;
    private final DeviceModelVersionRepository deviceModelVersionRepository;
    private final AsRequestRepository asRequestRepository;
    private final CenterRepository centerRepository;

    public DeviceService(
            DeviceRepository deviceRepository,
            DeviceModelRepository deviceModelRepository,
            DeviceModelVersionRepository deviceModelVersionRepository,
            AsRequestRepository asRequestRepository,
            CenterRepository centerRepository
    ) {
        this.deviceRepository = deviceRepository;
        this.deviceModelRepository = deviceModelRepository;
        this.deviceModelVersionRepository = deviceModelVersionRepository;
        this.asRequestRepository = asRequestRepository;
        this.centerRepository = centerRepository;
    }

    public List<DeviceCenterCountResponse> getDeviceCountByCenter(String searchKeyword) {
        String keyword = normalize(searchKeyword);
        List<DeviceCenterCountResponse> centerCounts = deviceRepository.countByCenter(keyword);

        long totalCount = centerCounts.stream()
                .mapToLong(DeviceCenterCountResponse::deviceCount)
                .sum();

        long unshippedCount = deviceRepository.countUnshippedDevices(keyword);

        List<DeviceCenterCountResponse> result = new ArrayList<>();
        result.add(new DeviceCenterCountResponse(null, "전체", totalCount));
        result.add(new DeviceCenterCountResponse(null, "미발송", unshippedCount));
        result.addAll(centerCounts);

        return result;
    }

    public Page<DeviceListResponse> searchDevices(DeviceSearchCondition condition, Pageable pageable) {
        return deviceRepository.searchDevices(
                condition.centerId(),
                condition.modelId(),
                normalize(condition.deviceStatusCd()),
                normalize(condition.rentalAvailabilityCd()),
                normalize(condition.searchKeyword()),
                pageable
        );
    }

    public DeviceCountResponse getDeviceCount(DeviceSearchCondition condition) {
        DeviceCountRow row = deviceRepository.countDevices(
                condition.centerId(),
                condition.modelId(),
                normalize(condition.deviceStatusCd()),
                normalize(condition.rentalAvailabilityCd()),
                normalize(condition.searchKeyword())
        );

        return new DeviceCountResponse(
                safeLong(row.getTotalCount()),
                safeLong(row.getUnshippedCount()),
                safeLong(row.getShippedCount()),
                safeLong(row.getReplacedCount()),
                safeLong(row.getDisposedCount()),
                safeLong(row.getRentedCount()),
                safeLong(row.getRentalWaitingCount()),
                safeLong(row.getAsReceivedCount()),
                safeLong(row.getAsInProgressCount()),
                safeLong(row.getReturnedCount())
        );
    }

    public List<DeviceStatusCountResponse> getDeviceCountByStatus(DeviceSearchCondition condition) {
        return deviceRepository.countDevicesByStatus(
                        condition.centerId(),
                        condition.modelId(),
                        normalize(condition.rentalAvailabilityCd()),
                        normalize(condition.searchKeyword())
                )
                .stream()
                .map(this::toDeviceStatusCountResponse)
                .toList();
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

    public Page<DeviceModelListResponse> searchDeviceModels(
            String searchKeyword,
            Pageable pageable
    ) {
        return deviceModelRepository.searchModels(
                normalize(searchKeyword),
                pageable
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

    public List<AsHistoryResponse> getDeviceAsHistory(Integer deviceId) {
        return asRequestRepository.findAsHistoryByDeviceId(deviceId)
                .stream()
                .map(this::toAsHistoryResponse)
                .toList();
    }

    @Transactional
    public DeviceCommandResponse createDevice(DeviceCreateRequest request) {
        String deviceNo = requireText(request.deviceNo(), "디바이스 ID는 필수입니다.");

        if (deviceRepository.existsActiveDeviceNo(deviceNo, null)) {
            throw new IllegalArgumentException("이미 등록된 디바이스 ID입니다. deviceNo=" + deviceNo);
        }

        Center center = centerRepository.findActiveById(request.centerId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 지점입니다. centerId=" + request.centerId()));

        DeviceModelVersion modelVersion = deviceModelVersionRepository.findActiveById(request.modelVersionId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 모델 버전입니다. modelVersionId=" + request.modelVersionId()));

        Device device = Device.create(
                modelVersion,
                center,
                deviceNo,
                requireText(request.deviceStatusCd(), "디바이스 상태 코드는 필수입니다."),
                requireText(request.rentalAvailabilityCd(), "임대 가능 상태 코드는 필수입니다."),
                request.batteryLevel(),
                request.warehousedAt(),
                normalize(request.remark()),
                request.sentToCenterAt(),
                normalize(request.shipmentStatusCd()),
                request.replacedAt(),
                normalize(request.replacementReason())
        );

        Device savedDevice = deviceRepository.save(device);

        return new DeviceCommandResponse(savedDevice.getDeviceId());
    }

    @Transactional
    public DeviceCommandResponse updateDevice(Integer deviceId, DeviceUpdateRequest request) {
        Device device = deviceRepository.findActiveById(deviceId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 디바이스입니다. deviceId=" + deviceId));

        String deviceNo = normalize(request.deviceNo());

        if (deviceNo != null && !deviceNo.equals(device.getDeviceNo())) {
            if (deviceRepository.existsActiveDeviceNo(deviceNo, deviceId)) {
                throw new IllegalArgumentException("이미 등록된 디바이스 ID입니다. deviceNo=" + deviceNo);
            }
        }

        Center center = null;
        if (request.centerId() != null) {
            center = centerRepository.findActiveById(request.centerId())
                    .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 지점입니다. centerId=" + request.centerId()));
        }

        DeviceModelVersion modelVersion = null;
        if (request.modelVersionId() != null) {
            modelVersion = deviceModelVersionRepository.findActiveById(request.modelVersionId())
                    .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 모델 버전입니다. modelVersionId=" + request.modelVersionId()));
        }

        device.update(
                modelVersion,
                center,
                deviceNo,
                normalize(request.deviceStatusCd()),
                normalize(request.rentalAvailabilityCd()),
                request.batteryLevel(),
                request.warehousedAt(),
                normalize(request.remark()),
                request.sentToCenterAt(),
                normalize(request.shipmentStatusCd()),
                request.replacedAt(),
                normalize(request.replacementReason())
        );

        return new DeviceCommandResponse(device.getDeviceId());
    }

    @Transactional
    public void deleteDevice(Integer deviceId) {
        Device device = deviceRepository.findActiveById(deviceId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 디바이스입니다. deviceId=" + deviceId));

        device.delete();
    }

    private DeviceStatusCountResponse toDeviceStatusCountResponse(DeviceStatusCountRow row) {
        return new DeviceStatusCountResponse(
                row.getDeviceStatusCd(),
                row.getDeviceStatusName(),
                safeLong(row.getDeviceCount())
        );
    }

    private AsHistoryResponse toAsHistoryResponse(AsHistoryRow row) {
        return new AsHistoryResponse(
                row.getAsId(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getUserId(),
                row.getUserName(),
                row.getRentalReceivedAt(),
                row.getRequestStatusCd(),
                row.getRequestTypeCd(),
                row.getReceivedAt(),
                row.getRequestDetail(),
                row.getCheckManagerNameSnapshot(),
                row.getCheckedAt(),
                row.getProcessResultDetail(),
                row.getRepairManagerNameSnapshot(),
                row.getCompletedAt(),
                row.getSymptom()
        );
    }

    private String requireText(String value, String message) {
        String normalized = normalize(value);

        if (normalized == null) {
            throw new IllegalArgumentException(message);
        }

        return normalized;
    }

    private long safeLong(Long value) {
        return value == null ? 0L : value;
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

    public DeviceDetailResponse getDeviceDetail(Integer deviceId) {
        DeviceDetailRow row = deviceRepository.findDeviceDetailById(deviceId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 디바이스입니다. deviceId=" + deviceId));

        return toDeviceDetailResponse(row);
    }

    private DeviceDetailResponse toDeviceDetailResponse(DeviceDetailRow row) {
        return new DeviceDetailResponse(
                row.getDeviceId(),
                row.getDeviceNo(),

                row.getCenterId(),
                row.getCenterName(),

                row.getModelId(),
                row.getModelName(),

                row.getModelVersionId(),
                row.getModelVersion(),

                row.getDeviceStatusCd(),
                row.getDeviceStatusName(),

                row.getRentalAvailabilityCd(),
                row.getRentalAvailabilityName(),

                row.getShipmentStatusCd(),
                row.getShipmentStatusName(),

                row.getBatteryLevel(),

                row.getWarehousedAt(),
                row.getSentToCenterAt(),
                row.getLastRentedAt(),
                row.getLastAsAt(),

                row.getReplacedAt(),
                row.getReplacementReason(),

                row.getDisposedAt(),
                row.getDisposalReasonCd(),
                row.getDisposalReasonDetail(),

                row.getStatusUpdatedAt(),

                row.getRemark(),

                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }
}