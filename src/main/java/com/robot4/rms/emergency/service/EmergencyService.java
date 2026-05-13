package com.robot4.rms.emergency.service;

import com.robot4.rms.emergency.dto.EmergencyListResponse;
import com.robot4.rms.emergency.dto.EmergencySearchCondition;
import com.robot4.rms.emergency.repository.EmergencyListRow;
import com.robot4.rms.emergency.repository.EmergencyLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.robot4.rms.emergency.dto.EmergencyDetailResponse;
import com.robot4.rms.emergency.repository.EmergencyDetailRow;
import java.time.LocalDateTime;
import com.robot4.rms.emergency.dto.EmergencyUserLogResponse;
import com.robot4.rms.emergency.repository.EmergencyUserLogRow;
import com.robot4.rms.emergency.dto.EmergencyCountResponse;
import com.robot4.rms.emergency.repository.EmergencyCountRow;
import com.robot4.rms.emergency.dto.EmergencyLogCommandResponse;
import com.robot4.rms.emergency.dto.EmergencyLogCreateRequest;
import com.robot4.rms.emergency.dto.EmergencyLogUpdateRequest;
import com.robot4.rms.emergency.entity.EmergencyLog;
import com.robot4.rms.emergency.dto.EmergencyLogReceiveRequest;
import com.robot4.rms.emergency.dto.EmergencyLogReceiveResponse;
@Service
@Transactional(readOnly = true)
public class EmergencyService {

    private final EmergencyLogRepository emergencyLogRepository;

    public EmergencyService(EmergencyLogRepository emergencyLogRepository) {
        this.emergencyLogRepository = emergencyLogRepository;
    }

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
        ).map(this::toEmergencyListResponse);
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

    private EmergencyListResponse toEmergencyListResponse(EmergencyListRow row) {
        return new EmergencyListResponse(
                row.getEmergencyLogId(),
                row.getDeviceId(),
                row.getDeviceNo(),
                row.getRentalId(),
                row.getCenterId(),
                row.getCenterName(),
                row.getModelId(),
                row.getModelName(),
                row.getUserId(),
                row.getUserName(),
                row.getEmergencyTypeCd(),
                row.getSeverityCd(),
                row.getActionStatusCd(),
                row.getRespRateAtEvent(),
                row.getActionContent(),
                row.getOccurredAt(),
                row.getRecentLocationAddress(),
                row.getRecentLatitude(),
                row.getRecentLongitude(),
                row.getLocationUpdatedAt(),
                row.getRemark()
        );
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
    public EmergencyDetailResponse getEmergencyDetail(Long emergencyLogId) {
        EmergencyDetailRow row = emergencyLogRepository.findEmergencyDetailById(emergencyLogId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 응급 정보입니다. emergencyLogId=" + emergencyLogId));

        return toEmergencyDetailResponse(row);
    }

    private EmergencyDetailResponse toEmergencyDetailResponse(EmergencyDetailRow row) {
        return new EmergencyDetailResponse(
                row.getEmergencyLogId(),

                row.getDeviceId(),
                row.getDeviceNo(),

                row.getRentalId(),

                row.getCenterId(),
                row.getCenterName(),

                row.getModelId(),
                row.getModelName(),

                row.getModelVersionId(),
                row.getModelVersion(),

                row.getUserId(),
                row.getUserName(),
                row.getUserPhone(),

                row.getEmergencyTypeCd(),
                row.getEmergencyTypeName(),

                row.getSeverityCd(),
                row.getSeverityName(),

                row.getActionStatusCd(),
                row.getActionStatusName(),

                row.getRespRateAtEvent(),

                row.getActionContent(),

                row.getOccurredAt(),

                row.getRecentLocationAddress(),
                row.getRecentLatitude(),
                row.getRecentLongitude(),
                row.getLocationUpdatedAt(),

                row.getRemark(),

                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }
    public Page<EmergencyUserLogResponse> getEmergencyLogsByUserId(
            Integer userId,
            String searchKeyword,
            Pageable pageable
    ) {
        if (userId == null) {
            throw new IllegalArgumentException("사용자 ID는 필수입니다.");
        }

        return emergencyLogRepository.findEmergencyLogsByUserId(
                userId,
                normalize(searchKeyword),
                pageable
        ).map(this::toEmergencyUserLogResponse);
    }

    private EmergencyUserLogResponse toEmergencyUserLogResponse(EmergencyUserLogRow row) {
        return new EmergencyUserLogResponse(
                row.getEmergencyLogId(),

                row.getUserId(),
                row.getUserName(),
                row.getUserPhone(),

                row.getDeviceId(),
                row.getDeviceNo(),

                row.getRentalId(),

                row.getCenterId(),
                row.getCenterName(),

                row.getModelId(),
                row.getModelName(),

                row.getModelVersionId(),
                row.getModelVersion(),

                row.getEmergencyTypeCd(),
                row.getEmergencyTypeName(),

                row.getSeverityCd(),
                row.getSeverityName(),

                row.getActionStatusCd(),
                row.getActionStatusName(),

                row.getRespRateAtEvent(),
                row.getActionContent(),

                row.getOccurredAt(),

                row.getRecentLocationAddress(),
                row.getRecentLatitude(),
                row.getRecentLongitude(),
                row.getLocationUpdatedAt(),

                row.getRemark(),

                row.getCreatedAt(),
                row.getUpdatedAt()
        );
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

        return new EmergencyCountResponse(
                safeLong(row.getTotalCount()),
                safeLong(row.getTodayCount()),
                safeLong(row.getRecentCount()),
                safeLong(row.getHighSeverityCount()),
                safeLong(row.getPendingActionCount()),
                safeLong(row.getCompletedActionCount())
        );
    }
    private long safeLong(Long value) {
        return value == null ? 0L : value;
    }
    @Transactional
    public EmergencyLogCommandResponse createEmergencyLog(EmergencyLogCreateRequest request) {
        validateDeviceExists(request.deviceId());
        validateRentalExists(request.rentalId());
        validateUserExists(request.userId());
        validateRentalMapping(request.rentalId(), request.deviceId(), request.userId());

        EmergencyLog emergencyLog = EmergencyLog.create(
                request.deviceId(),
                request.rentalId(),
                request.userId(),
                request.occurredAt(),
                requireText(request.emergencyTypeCd(), "응급 유형 코드는 필수입니다."),
                normalize(request.severityCd()),
                normalize(request.actionStatusCd()),
                request.respRateAtEvent(),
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
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 응급 정보입니다. emergencyLogId=" + emergencyLogId));

        if (request.deviceId() != null) {
            validateDeviceExists(request.deviceId());
        }

        if (request.rentalId() != null) {
            validateRentalExists(request.rentalId());
        }

        if (request.userId() != null) {
            validateUserExists(request.userId());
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

        validateRentalMapping(finalRentalId, finalDeviceId, finalUserId);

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
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 응급 정보입니다. emergencyLogId=" + emergencyLogId));

        emergencyLog.delete();
    }

    private void validateDeviceExists(Integer deviceId) {
        if (deviceId == null || emergencyLogRepository.countActiveDeviceById(deviceId) == 0) {
            throw new IllegalArgumentException("존재하지 않는 디바이스입니다. deviceId=" + deviceId);
        }
    }

    private void validateRentalExists(Long rentalId) {
        if (rentalId == null || emergencyLogRepository.countActiveRentalById(rentalId) == 0) {
            throw new IllegalArgumentException("존재하지 않는 임대 정보입니다. rentalId=" + rentalId);
        }
    }

    private void validateUserExists(Integer userId) {
        if (userId == null || emergencyLogRepository.countActiveUserById(userId) == 0) {
            throw new IllegalArgumentException("존재하지 않는 사용자입니다. userId=" + userId);
        }
    }

    private void validateRentalMapping(Long rentalId, Integer deviceId, Integer userId) {
        if (rentalId == null || deviceId == null || userId == null) {
            throw new IllegalArgumentException(
                    "임대 정보 검증에 필요한 값이 부족합니다. rentalId="
                            + rentalId + ", deviceId=" + deviceId + ", userId=" + userId
            );
        }

        if (emergencyLogRepository.countActiveRentalMapping(rentalId, deviceId, userId) == 0) {
            throw new IllegalArgumentException(
                    "임대 정보와 디바이스/사용자 정보가 일치하지 않습니다. rentalId="
                            + rentalId + ", deviceId=" + deviceId + ", userId=" + userId
            );
        }
    }

    private String requireText(String value, String message) {
        String normalized = normalize(value);

        if (normalized == null) {
            throw new IllegalArgumentException(message);
        }

        return normalized;
    }
    /**
     * 응급정보 수신 저장
     * POST /api/emergency/logs/receive
     *
     * 나중에 MQTT 응급 수신 로직에서 이 메서드를 그대로 호출하면 됩니다.
     */
    @Transactional
    public EmergencyLogReceiveResponse receiveEmergencyLog(EmergencyLogReceiveRequest request) {
        validateDeviceExists(request.deviceId());
        validateRentalExists(request.rentalId());
        validateUserExists(request.userId());
        validateRentalMapping(request.rentalId(), request.deviceId(), request.userId());

        LocalDateTime occurredAt = request.occurredAt() == null
                ? LocalDateTime.now()
                : request.occurredAt();

        String actionStatusCd = normalize(request.actionStatusCd());
        if (actionStatusCd == null) {
            actionStatusCd = "RECEIVED";
        }

        EmergencyLog emergencyLog = EmergencyLog.create(
                request.deviceId(),
                request.rentalId(),
                request.userId(),
                occurredAt,
                requireText(request.emergencyTypeCd(), "응급 유형 코드는 필수입니다."),
                normalize(request.severityCd()),
                actionStatusCd,
                request.respRateAtEvent(),
                normalize(request.actionContent()),
                normalize(request.remark())
        );

        EmergencyLog savedLog = emergencyLogRepository.save(emergencyLog);

        return new EmergencyLogReceiveResponse(savedLog.getEmergencyLogId());
    }
}