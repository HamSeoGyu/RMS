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
        ).map(AsRequestListResponse::from);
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

        return AsRequestDetailResponse.from(row);
    }

    public List<AsHistoryResponse> getAsHistoryByDeviceId(Integer deviceId) {
        referenceValidator.validateDeviceExists(deviceId);

        return asRequestRepository.findAsHistoryByDeviceId(deviceId)
                .stream()
                .map(AsHistoryResponse::from)
                .toList();
    }

    @Transactional
    public AsRequestCommandResponse createAsRequest(AsRequestCreateRequest request) {
        referenceValidator.validateDeviceExists(request.getDeviceId());
        referenceValidator.validateUserExists(request.getUserId());
        referenceValidator.validateCenterExists(request.getCenterId());

        AsRequest asRequest = AsRequest.of(
                request,
                normalize(request.getRequestTypeCd()),
                normalize(request.getRequestStatusCd()),
                normalize(request.getCheckManagerNameSnapshot()),
                normalize(request.getRepairManagerNameSnapshot()),
                normalize(request.getSymptom()),
                normalize(request.getRequestDetail()),
                normalize(request.getProcessResultDetail()),
                normalize(request.getRemark())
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

        if (request.getDeviceId() != null) {
            referenceValidator.validateDeviceExists(request.getDeviceId());
        }

        if (request.getUserId() != null) {
            referenceValidator.validateUserExists(request.getUserId());
        }

        if (request.getCenterId() != null) {
            referenceValidator.validateCenterExists(request.getCenterId());
        }

        asRequest.update(
                request.getDeviceId(),
                request.getUserId(),
                request.getCenterId(),
                request.getCheckManagerId(),
                normalize(request.getCheckManagerNameSnapshot()),
                request.getRepairManagerId(),
                normalize(request.getRepairManagerNameSnapshot()),
                normalize(request.getRequestTypeCd()),
                normalize(request.getRequestStatusCd()),
                request.getReceivedAt(),
                request.getCheckedAt(),
                request.getPickedUpAt(),
                request.getCompletedAt(),
                request.getSentToManagementCompanyAt(),
                request.getReshippedAt(),
                normalize(request.getSymptom()),
                normalize(request.getRequestDetail()),
                normalize(request.getProcessResultDetail()),
                normalize(request.getRemark())
        );

        return new AsRequestCommandResponse(asRequest.getAsId());
    }

    @Transactional
    public void deleteAsRequest(Long asId) {
        AsRequest asRequest = asRequestRepository.findActiveById(asId)
                .orElseThrow(() -> new BusinessException(ErrorCode.AS_REQUEST_NOT_FOUND, "asId=" + asId));

        asRequest.delete();
    }

}