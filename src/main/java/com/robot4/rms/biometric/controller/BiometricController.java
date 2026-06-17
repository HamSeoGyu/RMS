package com.robot4.rms.biometric.controller;

import com.robot4.rms.biometric.dto.BiometricCurrentStatusResponse;
import com.robot4.rms.biometric.dto.BiometricDashboardResponse;
import com.robot4.rms.biometric.dto.BiometricModelCountResponse;
import com.robot4.rms.biometric.dto.BiometricSearchCondition;
import com.robot4.rms.biometric.dto.BiometricStatusSearchCondition;
import com.robot4.rms.biometric.service.BiometricService;
import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import com.robot4.rms.biometric.dto.BiometricUserLogResponse;
import java.util.List;
import com.robot4.rms.biometric.dto.BiometricLogCountResponse;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import com.robot4.rms.biometric.dto.BiometricLogDetailResponse;
import com.robot4.rms.biometric.dto.BiometricLogCommandResponse;
import com.robot4.rms.biometric.dto.BiometricLogCreateRequest;
import com.robot4.rms.biometric.dto.BiometricLogUpdateRequest;
import jakarta.validation.Valid;
import com.robot4.rms.biometric.dto.BiometricStatusReceiveRequest;
import com.robot4.rms.biometric.dto.BiometricStatusReceiveResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;

import static com.robot4.rms.global.security.RoleExpressions.ADMIN_OR_MANAGEMENT;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
@RestController
@RequestMapping("/api/biometric")
@RequiredArgsConstructor
public class BiometricController {

    private final BiometricService biometricService;

    /**
     * 생체 현재상태 목록 조회
     *
     * 예)
     * GET /api/biometric/status/list?page=0&size=20
     * GET /api/biometric/status/list?wearingYn=Y&page=0&size=20
     * GET /api/biometric/status/list?centerId=1&page=0&size=20
     */
    @GetMapping("/status/list")
    public ApiResponse<PageResponse<BiometricCurrentStatusResponse>> searchCurrentStatuses(
            @RequestParam(required = false) Integer centerId,
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String wearingYn,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        BiometricStatusSearchCondition condition = new BiometricStatusSearchCondition(
                centerId,
                modelId,
                userId,
                wearingYn,
                searchKeyword
        );

        Page<BiometricCurrentStatusResponse> page =
                biometricService.searchCurrentStatuses(condition, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }

    /**
     * 디바이스 사용 생체 정보: 모델별 총수량 / 사용중 수량 조회
     *
     * GET /api/biometric/logs/summary/by-model
     */
    @GetMapping("/logs/summary/by-model")
    public ApiResponse<List<BiometricModelCountResponse>> getBiometricCountByModel(
            @RequestParam(required = false) String searchKeyword
    ) {
        return ApiResponse.ok(biometricService.getBiometricCountByModel(searchKeyword));
    }

    /**
     * PDF 3쪽 디바이스 사용 생체 정보 화면 전용 통합 목록 조회
     *
     * GET /api/biometric/dashboard/list
     */
    @GetMapping("/dashboard/list")
    public ApiResponse<PageResponse<BiometricDashboardResponse>> searchBiometricDashboard(
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false) Integer centerId,
            @RequestParam(required = false) String wearingYn,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        BiometricSearchCondition condition = new BiometricSearchCondition(
                modelId,
                centerId,
                wearingYn,
                searchKeyword
        );

        Page<BiometricDashboardResponse> page =
                biometricService.searchBiometricDashboard(condition, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }
    /**
     * 사용자별 생체정보 이력 조회
     *
     * 예)
     * GET /api/biometric/logs/userid/1?page=0&size=20
     * GET /api/biometric/logs/userid/1?searchKeyword=CareWatch&page=0&size=20
     */
    @GetMapping("/logs/userid/{userId}")
    public ApiResponse<PageResponse<BiometricUserLogResponse>> getUserBiometricLogs(
            @PathVariable Integer userId,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<BiometricUserLogResponse> page =
                biometricService.getUserBiometricLogs(userId, searchKeyword, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }
    /**
     * 생체 로그 상세 조회
     *
     * 예)
     * GET /api/biometric/logs/detail/1
     */
    @GetMapping("/logs/detail/{logId}")
    public ApiResponse<BiometricLogDetailResponse> getBiometricLogDetail(
            @PathVariable Long logId
    ) {
        return ApiResponse.ok(biometricService.getBiometricLogDetail(logId));
    }
    /**
     * 생체 로그 통계 조회
     *
     * 예)
     * GET /api/biometric/logs/count
     * GET /api/biometric/logs/count?userId=1
     * GET /api/biometric/logs/count?fromDate=2026-05-01&toDate=2026-05-31
     */
    @GetMapping("/logs/count")
    public ApiResponse<BiometricLogCountResponse> getBiometricLogCount(
            @RequestParam(required = false) Integer centerId,
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Integer deviceId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,
            @RequestParam(required = false) String searchKeyword
    ) {
        return ApiResponse.ok(
                biometricService.getBiometricLogCount(
                        centerId,
                        modelId,
                        userId,
                        deviceId,
                        fromDate,
                        toDate,
                        searchKeyword
                )
        );
    }
    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @PostMapping("/logs")
    public ResponseEntity<ApiResponse<BiometricLogCommandResponse>> createBiometricLog(
            @Valid @RequestBody BiometricLogCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(biometricService.createBiometricLog(request)));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @PatchMapping("/logs/{logId}")
    public ApiResponse<BiometricLogCommandResponse> updateBiometricLog(
            @PathVariable Long logId,
            @Valid @RequestBody BiometricLogUpdateRequest request
    ) {
        return ApiResponse.ok(biometricService.updateBiometricLog(logId, request));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @DeleteMapping("/logs/{logId}")
    public ApiResponse<Void> deleteBiometricLog(
            @PathVariable Long logId
    ) {
        biometricService.deleteBiometricLog(logId);
        return ApiResponse.ok(null);
    }
    /**
     * 생체 현재상태 수신/갱신
     *
     * 예)
     * POST /api/biometric/status
     */
    @PostMapping("/status")
    public ResponseEntity<ApiResponse<BiometricStatusReceiveResponse>> receiveCurrentStatus(
            @Valid @RequestBody BiometricStatusReceiveRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(biometricService.receiveCurrentStatus(request)));
    }
}