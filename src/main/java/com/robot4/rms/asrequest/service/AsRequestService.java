package com.robot4.rms.asrequest.service;

import com.robot4.rms.asrequest.dto.AsHistoryResponse;
import com.robot4.rms.asrequest.dto.AsRequestCommandResponse;
import com.robot4.rms.asrequest.dto.AsRequestCreateRequest;
import com.robot4.rms.asrequest.dto.AsRequestDetailResponse;
import com.robot4.rms.asrequest.dto.AsRequestListResponse;
import com.robot4.rms.asrequest.dto.AsRequestSearchCondition;
import com.robot4.rms.asrequest.dto.AsRequestUpdateRequest;
import com.robot4.rms.asrequest.entity.AsRequest;
import com.robot4.rms.asrequest.repository.AsHistoryRow;
import com.robot4.rms.asrequest.repository.AsRequestRepository;
import com.robot4.rms.asrequest.repository.AsRequestRow;
import com.robot4.rms.center.repository.CenterRepository;
import com.robot4.rms.device.repository.DeviceRepository;
import com.robot4.rms.user.repository.AppUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AsRequestService {

    private final AsRequestRepository asRequestRepository;
    private final DeviceRepository deviceRepository;
    private final AppUserRepository appUserRepository;
    private final CenterRepository centerRepository;

    public AsRequestService(
            AsRequestRepository asRequestRepository,
            DeviceRepository deviceRepository,
            AppUserRepository appUserRepository,
            CenterRepository centerRepository
    ) {
        this.asRequestRepository = asRequestRepository;
        this.deviceRepository = deviceRepository;
        this.appUserRepository = appUserRepository;
        this.centerRepository = centerRepository;
    }

    public Page<AsRequestListResponse> searchAsRequests(
            AsRequestSearchCondition condition,
            Pageable pageable
    ) {
        return asRequestRepository.searchAsRequests(
                condition.deviceId(),
                condition.userId(),
                condition.centerId(),
                normalize(condition.requestTypeCd()),
                normalize(condition.requestStatusCd()),
                normalize(condition.searchKeyword()),
                condition.receivedFrom(),
                condition.receivedTo(),
                pageable
        ).map(this::toListResponse);
    }

    public AsRequestDetailResponse getAsRequestDetail(Long asId) {
        AsRequestRow row = asRequestRepository.findAsRequestDetailById(asId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 AS 요청입니다. asId=" + asId));

        return toDetailResponse(row);
    }

    public List<AsHistoryResponse> getAsHistoryByDeviceId(Integer deviceId) {
        validateDeviceExists(deviceId);

        return asRequestRepository.findAsHistoryByDeviceId(deviceId)
                .stream()
                .map(this::toHistoryResponse)
                .toList();
    }

    @Transactional
    public AsRequestCommandResponse createAsRequest(AsRequestCreateRequest request) {
        validateDeviceExists(request.deviceId());
        validateUserExists(request.userId());
        validateCenterExists(request.centerId());

        AsRequest asRequest = AsRequest.create(
                request.deviceId(),
                request.userId(),
                request.centerId(),
                request.checkManagerId(),
                normalize(request.checkManagerNameSnapshot()),
                request.repairManagerId(),
                normalize(request.repairManagerNameSnapshot()),
                normalize(request.requestTypeCd()),
                normalize(request.requestStatusCd()),
                request.receivedAt(),
                request.checkedAt(),
                request.pickedUpAt(),
                request.completedAt(),
                request.sentToManagementCompanyAt(),
                request.reshippedAt(),
                normalize(request.symptom()),
                normalize(request.requestDetail()),
                normalize(request.processResultDetail()),
                normalize(request.remark())
        );

        AsRequest savedAsRequest = asRequestRepository.save(asRequest);

        return new AsRequestCommandResponse(savedAsRequest.getAsId());
    }

    @Transactional
    public AsRequestCommandResponse updateAsRequest(
            Long asId,
            AsRequestUpdateRequest request
    ) {
        AsRequest asRequest = asRequestRepository.findActiveById(asId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 AS 요청입니다. asId=" + asId));

        if (request.deviceId() != null) {
            validateDeviceExists(request.deviceId());
        }

        if (request.userId() != null) {
            validateUserExists(request.userId());
        }

        if (request.centerId() != null) {
            validateCenterExists(request.centerId());
        }

        asRequest.update(
                request.deviceId(),
                request.userId(),
                request.centerId(),
                request.checkManagerId(),
                normalize(request.checkManagerNameSnapshot()),
                request.repairManagerId(),
                normalize(request.repairManagerNameSnapshot()),
                normalize(request.requestTypeCd()),
                normalize(request.requestStatusCd()),
                request.receivedAt(),
                request.checkedAt(),
                request.pickedUpAt(),
                request.completedAt(),
                request.sentToManagementCompanyAt(),
                request.reshippedAt(),
                normalize(request.symptom()),
                normalize(request.requestDetail()),
                normalize(request.processResultDetail()),
                normalize(request.remark())
        );

        return new AsRequestCommandResponse(asRequest.getAsId());
    }

    @Transactional
    public void deleteAsRequest(Long asId) {
        AsRequest asRequest = asRequestRepository.findActiveById(asId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 AS 요청입니다. asId=" + asId));

        asRequest.delete();
    }

    private void validateDeviceExists(Integer deviceId) {
        deviceRepository.findActiveById(deviceId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 디바이스입니다. deviceId=" + deviceId));
    }

    private void validateUserExists(Integer userId) {
        appUserRepository.findActiveById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다. userId=" + userId));
    }

    private void validateCenterExists(Integer centerId) {
        centerRepository.findActiveById(centerId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 센터입니다. centerId=" + centerId));
    }

    private AsRequestListResponse toListResponse(AsRequestRow row) {
        return new AsRequestListResponse(
                row.getAsId(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getUserId(),
                row.getUserName(),
                row.getCenterId(),
                row.getCenterName(),
                row.getRequestTypeCd(),
                row.getRequestStatusCd(),
                row.getReceivedAt(),
                row.getCheckedAt(),
                row.getCompletedAt(),
                row.getSymptom(),
                row.getActiveYn(),
                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }

    private AsRequestDetailResponse toDetailResponse(AsRequestRow row) {
        return new AsRequestDetailResponse(
                row.getAsId(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getUserId(),
                row.getUserName(),
                row.getCenterId(),
                row.getCenterName(),
                row.getCheckManagerId(),
                row.getCheckManagerNameSnapshot(),
                row.getRepairManagerId(),
                row.getRepairManagerNameSnapshot(),
                row.getRequestTypeCd(),
                row.getRequestStatusCd(),
                row.getReceivedAt(),
                row.getCheckedAt(),
                row.getPickedUpAt(),
                row.getCompletedAt(),
                row.getSentToManagementCompanyAt(),
                row.getReshippedAt(),
                row.getSymptom(),
                row.getRequestDetail(),
                row.getProcessResultDetail(),
                row.getRemark(),
                row.getActiveYn(),
                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }

    private AsHistoryResponse toHistoryResponse(AsHistoryRow row) {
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

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}