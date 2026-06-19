package com.robot4.rms.biometric.service;

import com.robot4.rms.biometric.dto.*;
import com.robot4.rms.biometric.entity.BiometricCurrentStatus;
import com.robot4.rms.biometric.entity.BiometricLog;
import com.robot4.rms.biometric.repository.*;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import com.robot4.rms.global.validator.ReferenceValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.robot4.rms.global.util.TextUtils.normalize;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BiometricService {

    private final BiometricRepository biometricRepository;
    private final BiometricCurrentStatusRepository biometricCurrentStatusRepository;
    private final ReferenceValidator referenceValidator;

    /**
     * 디바이스 사용 생체 정보 왼쪽 패널:
     * 모델별 총수량 / 사용중 수량 조회
     */
    public List<BiometricModelCountResponse> getBiometricCountByModel(String searchKeyword) {
        String keyword = normalize(searchKeyword);

        List<BiometricModelCountRow> rows = biometricRepository.countByModel(keyword);

        long totalDeviceCount = rows.stream()
                .mapToLong(row -> row.getTotalDeviceCount() == null ? 0L : row.getTotalDeviceCount())
                .sum();

        long usingDeviceCount = rows.stream()
                .mapToLong(row -> row.getUsingDeviceCount() == null ? 0L : row.getUsingDeviceCount())
                .sum();

        List<BiometricModelCountResponse> result = new ArrayList<>();
        result.add(new BiometricModelCountResponse(null, "전체", totalDeviceCount, usingDeviceCount));

        rows.stream()
                .map(BiometricModelCountResponse::from)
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
        ).map(BiometricDashboardResponse::from);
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
        ).map(BiometricCurrentStatusResponse::from);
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
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "userId는 필수입니다.");
        }

        return biometricRepository.findUserBiometricLogs(
                userId,
                normalize(searchKeyword),
                pageable
        ).map(BiometricUserLogResponse::from);
    }

    /**
     * 생체 로그 상세 조회
     * GET /api/biometric/logs/detail/{logId}
     */
    public BiometricLogDetailResponse getBiometricLogDetail(Long logId) {
        if (logId == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "logId는 필수입니다.");
        }

        BiometricLogDetailRow row = biometricRepository.findBiometricLogDetailById(logId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BIOMETRIC_LOG_NOT_FOUND, "logId=" + logId));

        return BiometricLogDetailResponse.from(row);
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

        return BiometricLogCountResponse.from(row);
    }

    /**
     * 생체 로그 등록
     * POST /api/biometric/logs
     */
    @Transactional
    public BiometricLogCommandResponse createBiometricLog(BiometricLogCreateRequest request) {
        referenceValidator.validateDeviceExists(request.getDeviceId());
        referenceValidator.validateRentalExists(request.getRentalId());
        referenceValidator.validateUserExists(request.getUserId());
        referenceValidator.validateRentalMapping(
                request.getRentalId(),
                request.getDeviceId(),
                request.getUserId()
        );

        if (biometricRepository.countActiveDailyLog(
                request.getDeviceId(),
                request.getUserId(),
                request.getLogDate()
        ) > 0) {
            throw new BusinessException(
                    ErrorCode.BIOMETRIC_LOG_DUPLICATED,
                    "deviceId=" + request.getDeviceId()
                            + ", userId=" + request.getUserId()
                            + ", logDate=" + request.getLogDate()
            );
        }

        BiometricLog biometricLog = BiometricLog.of(request, normalize(request.getRemark()));

        try {
            BiometricLog savedLog = biometricRepository.save(biometricLog);
            return new BiometricLogCommandResponse(savedLog.getLogId());
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.BIOMETRIC_LOG_DUPLICATED,
                    "동시 요청으로 인한 중복입니다. deviceId=" + request.getDeviceId()
                            + ", userId=" + request.getUserId()
                            + ", logDate=" + request.getLogDate());
        }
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
                .orElseThrow(() -> new BusinessException(ErrorCode.BIOMETRIC_LOG_NOT_FOUND, "logId=" + logId));

        if (request.getDeviceId() != null) {
            referenceValidator.validateDeviceExists(request.getDeviceId());
        }

        if (request.getRentalId() != null) {
            referenceValidator.validateRentalExists(request.getRentalId());
        }

        if (request.getUserId() != null) {
            referenceValidator.validateUserExists(request.getUserId());
        }

        Integer finalDeviceId = request.getDeviceId() != null
                ? request.getDeviceId()
                : biometricLog.getDeviceId();

        Long finalRentalId = request.getRentalId() != null
                ? request.getRentalId()
                : biometricLog.getRentalId();

        Integer finalUserId = request.getUserId() != null
                ? request.getUserId()
                : biometricLog.getUserId();

        referenceValidator.validateRentalMapping(finalRentalId, finalDeviceId, finalUserId);

        biometricLog.update(
                request.getDeviceId(),
                request.getRentalId(),
                request.getUserId(),
                request.getLogDate(),
                request.getDailyUsageMins(),
                request.getAvgRespRate(),
                request.getDailySteps(),
                normalize(request.getRemark())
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
                .orElseThrow(() -> new BusinessException(ErrorCode.BIOMETRIC_LOG_NOT_FOUND, "logId=" + logId));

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
        referenceValidator.validateDeviceExists(request.getDeviceId());
        referenceValidator.validateRentalExists(request.getRentalId());
        referenceValidator.validateUserExists(request.getUserId());
        referenceValidator.validateRentalMapping(
                request.getRentalId(),
                request.getDeviceId(),
                request.getUserId()
        );

        String normalizedWearingYn = normalize(request.getWearingYn());
        String finalWearingYn = normalizedWearingYn == null ? "N" : normalizedWearingYn;

        BiometricCurrentStatus currentStatus;

        var currentStatusOpt = biometricCurrentStatusRepository
                .findByDeviceIdForReceive(request.getDeviceId());

        if (currentStatusOpt.isPresent()) {
            currentStatus = currentStatusOpt.get();

            currentStatus.receive(
                    request.getRentalId(),
                    request.getUserId(),
                    request.getBatteryLevel(),
                    finalWearingYn,
                    request.getRespRate(),
                    request.getHeartRate(),
                    request.getStepCount(),
                    request.getLatitude(),
                    request.getLongitude(),
                    normalize(request.getLocationAddress()),
                    request.getLastReceivedAt()
            );
        } else {
            currentStatus = BiometricCurrentStatus.of(
                    request,
                    finalWearingYn,
                    normalize(request.getLocationAddress())
            );
        }

        BiometricCurrentStatus savedStatus = biometricCurrentStatusRepository.save(currentStatus);

        saveOrUpdateDailyBiometricLog(request);

        return new BiometricStatusReceiveResponse(savedStatus.getDeviceId());
    }

    private void saveOrUpdateDailyBiometricLog(BiometricStatusReceiveRequest request) {
        LocalDate logDate = resolveLogDate(request.getLastReceivedAt());

        BiometricLog biometricLog = biometricRepository.findTodayLogForReceive(
                request.getDeviceId(),
                request.getUserId(),
                logDate
        ).orElseGet(() -> BiometricLog.ofAuto(
                request.getDeviceId(),
                request.getRentalId(),
                request.getUserId(),
                logDate,
                request.getRespRate(),
                request.getStepCount()
        ));

        biometricLog.applyReceivedStatus(
                request.getRespRate(),
                request.getStepCount()
        );

        biometricRepository.save(biometricLog);
    }

    private LocalDate resolveLogDate(LocalDateTime lastReceivedAt) {
        if (lastReceivedAt == null) {
            return LocalDate.now();
        }

        return lastReceivedAt.toLocalDate();
    }

}