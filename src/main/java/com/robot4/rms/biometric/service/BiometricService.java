package com.robot4.rms.biometric.service;

import com.robot4.rms.biometric.dto.BiometricCurrentStatusResponse;
import com.robot4.rms.biometric.dto.BiometricDashboardResponse;
import com.robot4.rms.biometric.dto.BiometricLogCommandResponse;
import com.robot4.rms.biometric.dto.BiometricLogCountResponse;
import com.robot4.rms.biometric.dto.BiometricLogCreateRequest;
import com.robot4.rms.biometric.dto.BiometricLogDetailResponse;
import com.robot4.rms.biometric.dto.BiometricLogUpdateRequest;
import com.robot4.rms.biometric.dto.BiometricModelCountResponse;
import com.robot4.rms.biometric.dto.BiometricSearchCondition;
import com.robot4.rms.biometric.dto.BiometricStatusReceiveRequest;
import com.robot4.rms.biometric.dto.BiometricStatusReceiveResponse;
import com.robot4.rms.biometric.dto.BiometricStatusSearchCondition;
import com.robot4.rms.biometric.dto.BiometricUserLogResponse;
import com.robot4.rms.biometric.entity.BiometricCurrentStatus;
import com.robot4.rms.biometric.entity.BiometricLog;
import com.robot4.rms.biometric.repository.BiometricCurrentStatusRepository;
import com.robot4.rms.biometric.repository.BiometricCurrentStatusRow;
import com.robot4.rms.biometric.repository.BiometricDashboardRow;
import com.robot4.rms.biometric.repository.BiometricLogCountRow;
import com.robot4.rms.biometric.repository.BiometricLogDetailRow;
import com.robot4.rms.biometric.repository.BiometricModelCountRow;
import com.robot4.rms.biometric.repository.BiometricRepository;
import com.robot4.rms.biometric.repository.BiometricUserLogRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BiometricService {

    private final BiometricRepository biometricRepository;
    private final BiometricCurrentStatusRepository biometricCurrentStatusRepository;

    public BiometricService(
            BiometricRepository biometricRepository,
            BiometricCurrentStatusRepository biometricCurrentStatusRepository
    ) {
        this.biometricRepository = biometricRepository;
        this.biometricCurrentStatusRepository = biometricCurrentStatusRepository;
    }

    /**
     * 디바이스 사용 생체 정보 왼쪽 패널:
     * 모델별 총수량 / 사용중 수량 조회
     */
    public List<BiometricModelCountResponse> getBiometricCountByModel(String searchKeyword) {
        String keyword = normalize(searchKeyword);

        List<BiometricModelCountRow> rows = biometricRepository.countByModel(keyword);

        long totalDeviceCount = rows.stream()
                .mapToLong(row -> safeLong(row.getTotalDeviceCount()))
                .sum();

        long usingDeviceCount = rows.stream()
                .mapToLong(row -> safeLong(row.getUsingDeviceCount()))
                .sum();

        List<BiometricModelCountResponse> result = new ArrayList<>();
        result.add(new BiometricModelCountResponse(null, "전체", totalDeviceCount, usingDeviceCount));

        rows.stream()
                .map(this::toModelCountResponse)
                .forEach(result::add);

        return result;
    }

    /**
     * PDF 3쪽 디바이스 사용 생체 정보 화면 전용 통합 목록 조회
     */
    public Page<BiometricDashboardResponse> searchBiometricDashboard(
            BiometricSearchCondition condition,
            Pageable pageable
    ) {
        return biometricRepository.searchBiometricDashboard(
                condition.modelId(),
                condition.centerId(),
                normalize(condition.wearingYn()),
                normalize(condition.searchKeyword()),
                pageable
        ).map(this::toBiometricDashboardResponse);
    }

    /**
     * 생체 현재상태 목록 조회
     * GET /api/biometric/status/list
     */
    public Page<BiometricCurrentStatusResponse> searchCurrentStatuses(
            BiometricStatusSearchCondition condition,
            Pageable pageable
    ) {
        return biometricRepository.searchCurrentStatuses(
                condition.centerId(),
                condition.modelId(),
                condition.userId(),
                normalize(condition.wearingYn()),
                normalize(condition.searchKeyword()),
                pageable
        ).map(this::toBiometricCurrentStatusResponse);
    }

    /**
     * 사용자별 생체정보 이력 조회
     * GET /api/biometric/logs/userid/{userId}
     */
    public Page<BiometricUserLogResponse> getUserBiometricLogs(
            Integer userId,
            String searchKeyword,
            Pageable pageable
    ) {
        if (userId == null) {
            throw new IllegalArgumentException("사용자 ID는 필수입니다.");
        }

        return biometricRepository.findUserBiometricLogs(
                userId,
                normalize(searchKeyword),
                pageable
        ).map(this::toBiometricUserLogResponse);
    }

    /**
     * 생체 로그 상세 조회
     * GET /api/biometric/logs/detail/{logId}
     */
    public BiometricLogDetailResponse getBiometricLogDetail(Long logId) {
        if (logId == null) {
            throw new IllegalArgumentException("생체 로그 ID는 필수입니다.");
        }

        BiometricLogDetailRow row = biometricRepository.findBiometricLogDetailById(logId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 생체 로그입니다. logId=" + logId));

        return toBiometricLogDetailResponse(row);
    }

    /**
     * 생체 로그 통계 조회
     * GET /api/biometric/logs/count
     */
    public BiometricLogCountResponse getBiometricLogCount(
            Integer centerId,
            Integer modelId,
            Integer userId,
            Integer deviceId,
            LocalDate fromDate,
            LocalDate toDate,
            String searchKeyword
    ) {
        BiometricLogCountRow row = biometricRepository.countBiometricLogs(
                centerId,
                modelId,
                userId,
                deviceId,
                fromDate,
                toDate,
                normalize(searchKeyword)
        );

        return new BiometricLogCountResponse(
                safeLong(row.getTotalLogCount()),
                safeLong(row.getTodayLogCount()),
                safeLong(row.getUserCount()),
                safeLong(row.getDeviceCount()),
                safeLong(row.getTotalUsageMins()),
                safeBigDecimal(row.getAvgRespRate()),
                safeLong(row.getTotalSteps())
        );
    }

    /**
     * 생체 로그 등록
     * POST /api/biometric/logs
     */
    @Transactional
    public BiometricLogCommandResponse createBiometricLog(BiometricLogCreateRequest request) {
        validateDeviceExists(request.deviceId());
        validateRentalExists(request.rentalId());
        validateUserExists(request.userId());
        validateRentalMapping(request.rentalId(), request.deviceId(), request.userId());

        if (biometricRepository.countActiveDailyLog(
                request.deviceId(),
                request.userId(),
                request.logDate()
        ) > 0) {
            throw new IllegalArgumentException(
                    "이미 해당 날짜의 생체 로그가 존재합니다. deviceId="
                            + request.deviceId()
                            + ", userId="
                            + request.userId()
                            + ", logDate="
                            + request.logDate()
            );
        }

        BiometricLog biometricLog = BiometricLog.create(
                request.deviceId(),
                request.rentalId(),
                request.userId(),
                request.logDate(),
                request.dailyUsageMins(),
                request.avgRespRate(),
                request.dailySteps(),
                normalize(request.remark())
        );

        BiometricLog savedLog = biometricRepository.save(biometricLog);

        return new BiometricLogCommandResponse(savedLog.getLogId());
    }

    /**
     * 생체 로그 수정
     * PATCH /api/biometric/logs/{logId}
     */
    @Transactional
    public BiometricLogCommandResponse updateBiometricLog(
            Long logId,
            BiometricLogUpdateRequest request
    ) {
        BiometricLog biometricLog = biometricRepository.findActiveLogById(logId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 생체 로그입니다. logId=" + logId));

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
                : biometricLog.getDeviceId();

        Long finalRentalId = request.rentalId() != null
                ? request.rentalId()
                : biometricLog.getRentalId();

        Integer finalUserId = request.userId() != null
                ? request.userId()
                : biometricLog.getUserId();

        validateRentalMapping(finalRentalId, finalDeviceId, finalUserId);

        biometricLog.update(
                request.deviceId(),
                request.rentalId(),
                request.userId(),
                request.logDate(),
                request.dailyUsageMins(),
                request.avgRespRate(),
                request.dailySteps(),
                normalize(request.remark())
        );

        return new BiometricLogCommandResponse(biometricLog.getLogId());
    }

    /**
     * 생체 로그 삭제
     * DELETE /api/biometric/logs/{logId}
     */
    @Transactional
    public void deleteBiometricLog(Long logId) {
        BiometricLog biometricLog = biometricRepository.findActiveLogById(logId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 생체 로그입니다. logId=" + logId));

        biometricLog.delete();
    }

    /**
     * 생체 현재상태 수신/갱신
     * POST /api/biometric/status/receive
     *
     * biometric_current_status 저장/갱신 후
     * biometric_log에도 일별 로그를 자동 저장/갱신합니다.
     */
    @Transactional
    public BiometricStatusReceiveResponse receiveCurrentStatus(BiometricStatusReceiveRequest request) {
        validateDeviceExists(request.deviceId());
        validateRentalExists(request.rentalId());
        validateUserExists(request.userId());
        validateRentalMapping(request.rentalId(), request.deviceId(), request.userId());

        String normalizedWearingYn = normalize(request.wearingYn());
        String finalWearingYn = normalizedWearingYn == null ? "N" : normalizedWearingYn;

        BiometricCurrentStatus currentStatus = biometricCurrentStatusRepository
                .findByDeviceIdForReceive(request.deviceId())
                .orElseGet(() -> BiometricCurrentStatus.create(
                        request.deviceId(),
                        request.rentalId(),
                        request.userId(),
                        request.batteryLevel(),
                        finalWearingYn,
                        request.respRate(),
                        request.heartRate(),
                        request.stepCount(),
                        request.latitude(),
                        request.longitude(),
                        normalize(request.locationAddress()),
                        request.lastReceivedAt()
                ));

        currentStatus.receive(
                request.rentalId(),
                request.userId(),
                request.batteryLevel(),
                finalWearingYn,
                request.respRate(),
                request.heartRate(),
                request.stepCount(),
                request.latitude(),
                request.longitude(),
                normalize(request.locationAddress()),
                request.lastReceivedAt()
        );

        BiometricCurrentStatus savedStatus = biometricCurrentStatusRepository.save(currentStatus);

        saveOrUpdateDailyBiometricLog(request);

        return new BiometricStatusReceiveResponse(savedStatus.getDeviceId());
    }

    private void saveOrUpdateDailyBiometricLog(BiometricStatusReceiveRequest request) {
        LocalDate logDate = resolveLogDate(request.lastReceivedAt());

        BiometricLog biometricLog = biometricRepository.findTodayLogForReceive(
                request.deviceId(),
                request.userId(),
                logDate
        ).orElseGet(() -> BiometricLog.create(
                request.deviceId(),
                request.rentalId(),
                request.userId(),
                logDate,
                0,
                request.respRate(),
                request.stepCount() == null ? 0 : request.stepCount(),
                "생체 현재상태 수신으로 자동 생성"
        ));

        biometricLog.applyReceivedStatus(
                request.respRate(),
                request.stepCount()
        );

        biometricRepository.save(biometricLog);
    }

    private LocalDate resolveLogDate(LocalDateTime lastReceivedAt) {
        if (lastReceivedAt == null) {
            return LocalDate.now();
        }

        return lastReceivedAt.toLocalDate();
    }

    private BiometricModelCountResponse toModelCountResponse(BiometricModelCountRow row) {
        return new BiometricModelCountResponse(
                row.getModelId(),
                row.getModelName(),
                safeLong(row.getTotalDeviceCount()),
                safeLong(row.getUsingDeviceCount())
        );
    }

    private BiometricDashboardResponse toBiometricDashboardResponse(BiometricDashboardRow row) {
        return new BiometricDashboardResponse(
                row.getCenterId(),
                row.getCenterName(),

                row.getDeviceId(),
                row.getDeviceNo(),

                row.getModelId(),
                row.getModelName(),

                row.getModelVersionId(),
                row.getModelVersion(),

                row.getBatteryLevel(),

                row.getUserId(),
                row.getUserName(),

                row.getRecentUseDate(),
                row.getRecentUseTime(),

                row.getDailyUsageMins(),
                row.getAvgRespRate(),
                row.getDailySteps(),

                safeLong(row.getTotalUsageMins()),
                safeLong(row.getTotalSteps()),

                row.getEmergencyTypeCd(),
                row.getEmergencyTypeName(),
                row.getEmergencyOccurredAt(),

                row.getLastReceivedAt(),

                row.getLocationAddress(),
                row.getLatitude(),
                row.getLongitude()
        );
    }

    private BiometricCurrentStatusResponse toBiometricCurrentStatusResponse(BiometricCurrentStatusRow row) {
        return new BiometricCurrentStatusResponse(
                row.getCenterId(),
                row.getCenterName(),

                row.getDeviceId(),
                row.getDeviceNo(),

                row.getModelId(),
                row.getModelName(),

                row.getModelVersionId(),
                row.getModelVersion(),

                row.getRentalId(),

                row.getUserId(),
                row.getUserName(),

                row.getBatteryLevel(),
                row.getWearingYn(),

                row.getRespRate(),
                row.getHeartRate(),
                row.getStepCount(),

                row.getLatitude(),
                row.getLongitude(),
                row.getLocationAddress(),

                row.getLastReceivedAt(),
                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }

    private BiometricUserLogResponse toBiometricUserLogResponse(BiometricUserLogRow row) {
        return new BiometricUserLogResponse(
                row.getLogId(),

                row.getUserId(),
                row.getUserName(),

                row.getDeviceId(),
                row.getDeviceNo(),

                row.getRentalId(),

                row.getCenterId(),
                row.getCenterName(),

                row.getModelId(),
                row.getModelName(),

                row.getModelVersionId(),
                row.getModelVersion(),

                row.getLogDate(),

                row.getDailyUsageMins(),
                row.getAvgRespRate(),
                row.getDailySteps(),

                row.getRemark(),

                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }

    private BiometricLogDetailResponse toBiometricLogDetailResponse(BiometricLogDetailRow row) {
        return new BiometricLogDetailResponse(
                row.getLogId(),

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

                row.getLogDate(),

                row.getDailyUsageMins(),
                row.getAvgRespRate(),
                row.getDailySteps(),

                row.getRemark(),

                row.getCreatedAt(),
                row.getUpdatedAt()
        );
    }

    private void validateDeviceExists(Integer deviceId) {
        if (deviceId == null || biometricRepository.countActiveDeviceById(deviceId) == 0) {
            throw new IllegalArgumentException("존재하지 않는 디바이스입니다. deviceId=" + deviceId);
        }
    }

    private void validateRentalExists(Long rentalId) {
        if (rentalId == null || biometricRepository.countActiveRentalById(rentalId) == 0) {
            throw new IllegalArgumentException("존재하지 않는 임대 정보입니다. rentalId=" + rentalId);
        }
    }

    private void validateUserExists(Integer userId) {
        if (userId == null || biometricRepository.countActiveUserById(userId) == 0) {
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

        if (biometricRepository.countActiveRentalMapping(rentalId, deviceId, userId) == 0) {
            throw new IllegalArgumentException(
                    "임대 정보와 디바이스/사용자 정보가 일치하지 않습니다. rentalId="
                            + rentalId + ", deviceId=" + deviceId + ", userId=" + userId
            );
        }
    }

    private long safeLong(Long value) {
        return value == null ? 0L : value;
    }

    private BigDecimal safeBigDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}