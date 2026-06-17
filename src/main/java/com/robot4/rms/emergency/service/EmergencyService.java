package com.robot4.rms.emergency.service;

import com.robot4.rms.emergency.dto.*;
import com.robot4.rms.emergency.entity.EmergencyLog;
import com.robot4.rms.emergency.repository.*;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import com.robot4.rms.global.validator.ReferenceValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static com.robot4.rms.global.util.TextUtils.normalize;
import static com.robot4.rms.global.util.TextUtils.requireText;
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class EmergencyService {

    private final EmergencyLogRepository emergencyLogRepository;
    private final ReferenceValidator referenceValidator;

    public Page<EmergencyListResponse> searchEmergencies(
            EmergencySearchCondition condition,
            Pageable pageable
    ) {
        return emergencyLogRepository.searchEmergencies(
                condition.centerId(),
                condition.modelId(),
                condition.userId(),
                normalize(condition.emergencyTypeCd()),
                normalize(condition.severityCd()),
                normalize(condition.actionStatusCd()),
                normalize(condition.searchKeyword()),
                condition.fromAt(),
                pageable
        ).map(EmergencyListResponse::from);
    }

    public Page<EmergencyListResponse> searchRealtimeEmergencies(
            Integer centerId,
            Integer modelId,
            Integer userId,
            String emergencyTypeCd,
            String severityCd,
            String actionStatusCd,
            String searchKeyword,
            Integer hours,
            Pageable pageable
    ) {
        int searchHours = hours == null ? 24 : hours;

        if (searchHours <= 0) {
            searchHours = 24;
        }

        LocalDateTime fromAt = LocalDateTime.now().minusHours(searchHours);

        EmergencySearchCondition condition = new EmergencySearchCondition(
                centerId,
                modelId,
                userId,
                emergencyTypeCd,
                severityCd,
                actionStatusCd,
                searchKeyword,
                fromAt
        );

        return searchEmergencies(condition, pageable);
    }

    public EmergencyDetailResponse getEmergencyDetail(Long emergencyLogId) {
        EmergencyDetailRow row = emergencyLogRepository.findEmergencyDetailById(emergencyLogId)
                .orElseThrow(() -> new BusinessException(ErrorCode.EMERGENCY_LOG_NOT_FOUND, "emergencyLogId=" + emergencyLogId));

        return EmergencyDetailResponse.from(row);
    }
    public Page<EmergencyUserLogResponse> getEmergencyLogsByUserId(
            Integer userId,
            String searchKeyword,
            Pageable pageable
    ) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "userId는 필수입니다.");
        }

        return emergencyLogRepository.findEmergencyLogsByUserId(
                userId,
                normalize(searchKeyword),
                pageable
        ).map(EmergencyUserLogResponse::from);
    }
    public EmergencyCountResponse getEmergencyCount(
            Integer centerId,
            Integer modelId,
            Integer userId,
            String emergencyTypeCd,
            String severityCd,
            String actionStatusCd,
            String searchKeyword,
            Integer hours
    ) {
        int searchHours = hours == null ? 24 : hours;

        if (searchHours <= 0) {
            searchHours = 24;
        }

        LocalDateTime recentFromAt = LocalDateTime.now().minusHours(searchHours);

        EmergencyCountRow row = emergencyLogRepository.countEmergencyLogs(
                centerId,
                modelId,
                userId,
                normalize(emergencyTypeCd),
                normalize(severityCd),
                normalize(actionStatusCd),
                normalize(searchKeyword),
                recentFromAt
        );

        return EmergencyCountResponse.from(row);
    }
    @Transactional
    public EmergencyLogCommandResponse createEmergencyLog(EmergencyLogCreateRequest request) {
        referenceValidator.validateDeviceExists(request.deviceId());
        referenceValidator.validateRentalExists(request.rentalId());
        referenceValidator.validateUserExists(request.userId());
        referenceValidator.validateRentalMapping(
                request.rentalId(),
                request.deviceId(),
                request.userId()
        );

        EmergencyLog emergencyLog = EmergencyLog.of(
                request,
                requireText(request.emergencyTypeCd(), "응급 유형 코드는 필수입니다."),
                normalize(request.severityCd()),
                normalize(request.actionStatusCd()),
                normalize(request.actionContent()),
                normalize(request.remark())
        );

        EmergencyLog savedLog = emergencyLogRepository.save(emergencyLog);

        return new EmergencyLogCommandResponse(savedLog.getEmergencyLogId());
    }

    @Transactional
    public EmergencyLogCommandResponse updateEmergencyLog(
            Long emergencyLogId,
            EmergencyLogUpdateRequest request
    ) {
        EmergencyLog emergencyLog = emergencyLogRepository.findActiveLogById(emergencyLogId)
                .orElseThrow(() -> new BusinessException(ErrorCode.EMERGENCY_LOG_NOT_FOUND, "emergencyLogId=" + emergencyLogId));

        if (request.deviceId() != null) {
            referenceValidator.validateDeviceExists(request.deviceId());
        }

        if (request.rentalId() != null) {
            referenceValidator.validateRentalExists(request.rentalId());
        }

        if (request.userId() != null) {
            referenceValidator.validateUserExists(request.userId());
        }

        Integer finalDeviceId = request.deviceId() != null
                ? request.deviceId()
                : emergencyLog.getDeviceId();

        Long finalRentalId = request.rentalId() != null
                ? request.rentalId()
                : emergencyLog.getRentalId();

        Integer finalUserId = request.userId() != null
                ? request.userId()
                : emergencyLog.getUserId();

        referenceValidator.validateRentalMapping(finalRentalId, finalDeviceId, finalUserId);

        emergencyLog.update(
                request.deviceId(),
                request.rentalId(),
                request.userId(),
                request.occurredAt(),
                normalize(request.emergencyTypeCd()),
                normalize(request.severityCd()),
                normalize(request.actionStatusCd()),
                request.respRateAtEvent(),
                normalize(request.actionContent()),
                normalize(request.remark())
        );

        return new EmergencyLogCommandResponse(emergencyLog.getEmergencyLogId());
    }

    @Transactional
    public void deleteEmergencyLog(Long emergencyLogId) {
        EmergencyLog emergencyLog = emergencyLogRepository.findActiveLogById(emergencyLogId)
                .orElseThrow(() -> new BusinessException(ErrorCode.EMERGENCY_LOG_NOT_FOUND, "emergencyLogId=" + emergencyLogId));

        emergencyLog.delete();
    }



    /**
     * 응급정보 수신 저장
     * POST /api/emergency/logs/receive
     *
     * 나중에 MQTT 응급 수신 로직에서 이 메서드를 그대로 호출하면 됩니다.
     */
    @Transactional
    public EmergencyLogReceiveResponse receiveEmergencyLog(EmergencyLogReceiveRequest request) {
        referenceValidator.validateDeviceExists(request.deviceId());
        referenceValidator.validateRentalExists(request.rentalId());
        referenceValidator.validateUserExists(request.userId());
        referenceValidator.validateRentalMapping(
                request.rentalId(),
                request.deviceId(),
                request.userId()
        );

        LocalDateTime occurredAt = request.occurredAt() == null
                ? LocalDateTime.now()
                : request.occurredAt();

        String actionStatusCd = normalize(request.actionStatusCd());
        if (actionStatusCd == null) {
            actionStatusCd = "RECEIVED";
        }

        EmergencyLog emergencyLog = EmergencyLog.ofReceive(
                request,
                occurredAt,
                requireText(request.emergencyTypeCd(), "응급 유형 코드는 필수입니다."),
                actionStatusCd,
                normalize(request.severityCd()),
                normalize(request.actionContent()),
                normalize(request.remark())
        );

        EmergencyLog savedLog = emergencyLogRepository.save(emergencyLog);

        return new EmergencyLogReceiveResponse(savedLog.getEmergencyLogId());
    }
}