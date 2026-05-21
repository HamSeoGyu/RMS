package com.robot4.rms.asrequest.service;

import com.robot4.rms.asrequest.dto.*;
import com.robot4.rms.asrequest.entity.AsRequest;
import com.robot4.rms.asrequest.repository.AsCountByCenterRow;
import com.robot4.rms.asrequest.repository.AsHistoryRow;
import com.robot4.rms.asrequest.repository.AsRequestRepository;
import com.robot4.rms.asrequest.repository.AsRequestRow;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import com.robot4.rms.global.validator.ReferenceValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static com.robot4.rms.global.util.TextUtils.normalize;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AsRequestService {

    private final AsRequestRepository asRequestRepository;
    private final ReferenceValidator referenceValidator;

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

    /**
     * PDF 4페이지 좌측 패널: 지점별 (출고, AS총횟수, AS접수, AS진행).
     * 첫 행은 {centerId: null, centerName: "전체", ...} 합계.
     */
    public List<AsCountByCenterResponse> getAsCountByCenter(String searchKeyword) {
        String keyword = normalize(searchKeyword);

        List<AsCountByCenterRow> rows = asRequestRepository.countAsByCenter(keyword);

        long totalDevice = rows.stream().mapToLong(r -> safeLong(r.getDeviceCount())).sum();
        long totalAs = rows.stream().mapToLong(r -> safeLong(r.getAsTotalCount())).sum();
        long totalReceived = rows.stream().mapToLong(r -> safeLong(r.getAsReceivedCount())).sum();
        long totalInProgress = rows.stream().mapToLong(r -> safeLong(r.getAsInProgressCount())).sum();

        List<AsCountByCenterResponse> result = new ArrayList<>();
        result.add(new AsCountByCenterResponse(
                null,
                "전체",
                totalDevice,
                totalAs,
                totalReceived,
                totalInProgress
        ));

        rows.stream()
                .map(this::toCountByCenterResponse)
                .forEach(result::add);

        return result;
    }

    private AsCountByCenterResponse toCountByCenterResponse(AsCountByCenterRow row) {
        return new AsCountByCenterResponse(
                row.getCenterId(),
                row.getCenterName(),
                safeLong(row.getDeviceCount()),
                safeLong(row.getAsTotalCount()),
                safeLong(row.getAsReceivedCount()),
                safeLong(row.getAsInProgressCount())
        );
    }

    private long safeLong(Long value) {
        return value == null ? 0L : value;
    }

    public AsRequestDetailResponse getAsRequestDetail(Long asId) {
        AsRequestRow row = asRequestRepository.findAsRequestDetailById(asId)
                .orElseThrow(() -> new BusinessException(ErrorCode.AS_REQUEST_NOT_FOUND, "asId=" + asId));

        return toDetailResponse(row);
    }

    public List<AsHistoryResponse> getAsHistoryByDeviceId(Integer deviceId) {
        referenceValidator.validateDeviceExists(deviceId);

        return asRequestRepository.findAsHistoryByDeviceId(deviceId)
                .stream()
                .map(this::toHistoryResponse)
                .toList();
    }

    @Transactional
    public AsRequestCommandResponse createAsRequest(AsRequestCreateRequest request) {
        referenceValidator.validateDeviceExists(request.deviceId());
        referenceValidator.validateUserExists(request.userId());
        referenceValidator.validateCenterExists(request.centerId());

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
                .orElseThrow(() -> new BusinessException(ErrorCode.AS_REQUEST_NOT_FOUND, "asId=" + asId));

        if (request.deviceId() != null) {
            referenceValidator.validateDeviceExists(request.deviceId());
        }

        if (request.userId() != null) {
            referenceValidator.validateUserExists(request.userId());
        }

        if (request.centerId() != null) {
            referenceValidator.validateCenterExists(request.centerId());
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
                .orElseThrow(() -> new BusinessException(ErrorCode.AS_REQUEST_NOT_FOUND, "asId=" + asId));

        asRequest.delete();
    }


    private AsRequestListResponse toListResponse(AsRequestRow row) {
        return new AsRequestListResponse(
                row.getAsId(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getSentToCenterAt(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
                row.getUserId(),
                row.getUserName(),
                row.getCenterId(),
                row.getCenterName(),
                row.getRequestTypeCd(),
                row.getRequestStatusCd(),
                row.getReceivedAt(),
                row.getCheckManagerNameSnapshot(),
                row.getCheckedAt(),
                row.getPickedUpAt(),
                row.getRepairManagerNameSnapshot(),
                row.getCompletedAt(),
                row.getReshippedAt(),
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
                row.getSentToCenterAt(),
                row.getModelId(),
                row.getModelName(),
                row.getModelVersionId(),
                row.getModelVersion(),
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

}