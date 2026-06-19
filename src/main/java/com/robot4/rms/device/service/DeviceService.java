package com.robot4.rms.device.service;

import com.robot4.rms.asrequest.dto.AsHistoryResponse;
import com.robot4.rms.asrequest.repository.AsHistoryRow;
import com.robot4.rms.asrequest.repository.AsRequestRepository;
import com.robot4.rms.center.entity.Center;
import com.robot4.rms.center.repository.CenterRepository;
import com.robot4.rms.device.dto.*;
import com.robot4.rms.device.entity.Device;
import com.robot4.rms.device.dto.DeviceCreateRequest;
import com.robot4.rms.device.entity.DeviceModelVersion;
import com.robot4.rms.device.repository.*;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;

import static com.robot4.rms.global.util.TextUtils.normalize;
import static com.robot4.rms.global.util.TextUtils.requireText;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceModelVersionRepository deviceModelVersionRepository;
    private final CenterRepository centerRepository;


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

    public Page<DeviceListResponse> searchDevices(
            DeviceSearchCondition condition,
            Pageable pageable
    ) {
        return deviceRepository.searchDevices(
                condition.centerId(),
                condition.modelId(),
                normalize(condition.deviceStatusCd()),
                normalize(condition.rentalAvailabilityCd()),
                normalize(condition.searchKeyword()),
                pageable
        );
    }

    public DeviceDetailResponse getDeviceDetail(Integer deviceId) {
        DeviceDetailRow row = deviceRepository.findDeviceDetailById(deviceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_NOT_FOUND, "deviceId=" + deviceId));

        return DeviceDetailResponse.from(row);
    }

    public DeviceCountResponse getDeviceCount(DeviceSearchCondition condition) {
        DeviceCountRow row = deviceRepository.countDevices(
                condition.centerId(),
                condition.modelId(),
                normalize(condition.deviceStatusCd()),
                normalize(condition.rentalAvailabilityCd()),
                normalize(condition.searchKeyword())
        );

        return DeviceCountResponse.from(row);
    }

    public List<DeviceStatusCountResponse> getDeviceCountByStatus(DeviceSearchCondition condition) {
        return deviceRepository.countDevicesByStatus(
                        condition.centerId(),
                        condition.modelId(),
                        normalize(condition.rentalAvailabilityCd()),
                        normalize(condition.searchKeyword())
                )
                .stream()
                .map(DeviceStatusCountResponse::from)
                .toList();
    }

    @Transactional
    public DeviceCommandResponse createDevice(DeviceCreateRequest request) {
        String deviceNo = requireText(request.getDeviceNo(), "디바이스 ID는 필수입니다.");

        if (deviceRepository.existsActiveDeviceNo(deviceNo, null)) {
            throw new BusinessException(ErrorCode.DEVICE_NO_DUPLICATED, "deviceNo=" + deviceNo);
        }

        Center center = centerRepository.findActiveById(request.getCenterId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_NOT_FOUND, "centerId=" + request.getCenterId()));

        DeviceModelVersion modelVersion = deviceModelVersionRepository.findActiveById(request.getModelVersionId())
                .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_MODEL_VERSION_NOT_FOUND, "modelVersionId=" + request.getModelVersionId()));

        Device device = Device.of(
                request,
                modelVersion,
                center,
                deviceNo,
                requireText(request.getDeviceStatusCd(), "디바이스 상태 코드는 필수입니다."),
                requireText(request.getRentalAvailabilityCd(), "임대 가능 상태 코드는 필수입니다.")
        );

        try {
            Device savedDevice = deviceRepository.save(device);
            return new DeviceCommandResponse(savedDevice.getDeviceId());
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.DEVICE_NO_DUPLICATED, "동시 요청으로 인한 중복입니다. deviceNo=" + deviceNo);
        }
    }

    @Transactional
    public DeviceCommandResponse updateDevice(
            Integer deviceId,
            DeviceUpdateRequest request
    ) {
        Device device = deviceRepository.findActiveById(deviceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_NOT_FOUND, "deviceId=" + deviceId));

        String deviceNo = normalize(request.getDeviceNo());

        if (deviceNo != null && !deviceNo.equals(device.getDeviceNo())) {
            if (deviceRepository.existsActiveDeviceNo(deviceNo, deviceId)) {
                throw new BusinessException(ErrorCode.DEVICE_NO_DUPLICATED, "deviceNo=" + deviceNo);
            }
        }

        Center center = null;
        if (request.getCenterId() != null) {
            center = centerRepository.findActiveById(request.getCenterId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.CENTER_NOT_FOUND, "centerId=" + request.getCenterId()));
        }

        DeviceModelVersion modelVersion = null;
        if (request.getModelVersionId() != null) {
            modelVersion = deviceModelVersionRepository.findActiveById(request.getModelVersionId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_MODEL_VERSION_NOT_FOUND, "modelVersionId=" + request.getModelVersionId()));
        }

        device.update(
                modelVersion,
                center,
                deviceNo,
                normalize(request.getDeviceStatusCd()),
                normalize(request.getRentalAvailabilityCd()),
                request.getBatteryLevel(),
                request.getWarehousedAt(),
                normalize(request.getRemark()),
                request.getSentToCenterAt(),
                normalize(request.getShipmentStatusCd()),
                request.getReplacedAt(),
                normalize(request.getReplacementReason())
        );

        return new DeviceCommandResponse(device.getDeviceId());
    }

    @Transactional
    public void deleteDevice(Integer deviceId) {
        Device device = deviceRepository.findActiveById(deviceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DEVICE_NOT_FOUND, "deviceId=" + deviceId));

        device.delete();
    }

}