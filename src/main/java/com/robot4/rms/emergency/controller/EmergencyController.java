package com.robot4.rms.emergency.controller;

import com.robot4.rms.emergency.dto.EmergencyListResponse;
import com.robot4.rms.emergency.dto.EmergencySearchCondition;
import com.robot4.rms.emergency.service.EmergencyService;
import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.robot4.rms.emergency.dto.EmergencyDetailResponse;
import com.robot4.rms.emergency.dto.EmergencyUserLogResponse;
import com.robot4.rms.emergency.dto.EmergencyCountResponse;
import com.robot4.rms.emergency.dto.EmergencyLogCommandResponse;
import com.robot4.rms.emergency.dto.EmergencyLogCreateRequest;
import com.robot4.rms.emergency.dto.EmergencyLogUpdateRequest;
import jakarta.validation.Valid;
import com.robot4.rms.emergency.dto.EmergencyLogReceiveRequest;
import com.robot4.rms.emergency.dto.EmergencyLogReceiveResponse;
import jakarta.validation.Valid;

import static com.robot4.rms.global.security.RoleExpressions.ADMIN_OR_MANAGEMENT;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
@RestController
@RequestMapping("/api/emergency/logs")
@RequiredArgsConstructor
public class EmergencyController {

    private final EmergencyService emergencyService;

    /**
     * 응급정보 목록 조회
     *
     * 기존: GET /api/emergencies
     * 변경: GET /api/emergency/logs/list
     */
    @GetMapping("/list")
    public ApiResponse<PageResponse<EmergencyListResponse>> searchEmergencies(
            @RequestParam(required = false) Integer centerId,
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String emergencyTypeCd,
            @RequestParam(required = false) String severityCd,
            @RequestParam(required = false) String actionStatusCd,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        EmergencySearchCondition condition = new EmergencySearchCondition(
                centerId,
                modelId,
                userId,
                emergencyTypeCd,
                severityCd,
                actionStatusCd,
                searchKeyword,
                null
        );

        Page<EmergencyListResponse> page = emergencyService.searchEmergencies(condition, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }

    /**
     * 실시간 응급상황 목록 조회
     *
     * 기존: GET /api/emergencies/realtime
     * 변경: GET /api/emergency/logs/realtime
     */
    @GetMapping("/realtime")
    public ApiResponse<PageResponse<EmergencyListResponse>> searchRealtimeEmergencies(
            @RequestParam(required = false) Integer centerId,
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String emergencyTypeCd,
            @RequestParam(required = false) String severityCd,
            @RequestParam(required = false) String actionStatusCd,
            @RequestParam(required = false) String searchKeyword,
            @RequestParam(required = false) Integer hours,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<EmergencyListResponse> page = emergencyService.searchRealtimeEmergencies(
                centerId,
                modelId,
                userId,
                emergencyTypeCd,
                severityCd,
                actionStatusCd,
                searchKeyword,
                hours,
                pageable
        );

        return ApiResponse.ok(PageResponse.from(page));
    }
    /**
     * 응급정보 상세 조회
     *
     * 예)
     * GET /api/emergency/logs/detail/1
     */
    @GetMapping("/detail/{emergencyLogId}")
    public ApiResponse<EmergencyDetailResponse> getEmergencyDetail(
            @PathVariable Long emergencyLogId
    ) {
        return ApiResponse.ok(emergencyService.getEmergencyDetail(emergencyLogId));
    }
    /**
     * 사용자별 응급정보 이력 조회
     *
     * 예)
     * GET /api/emergency/logs/userid/1?page=0&size=20
     * GET /api/emergency/logs/userid/1?searchKeyword=FALL&page=0&size=20
     */
    @GetMapping("/userid/{userId}")
    public ApiResponse<PageResponse<EmergencyUserLogResponse>> getEmergencyLogsByUserId(
            @PathVariable Integer userId,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<EmergencyUserLogResponse> page =
                emergencyService.getEmergencyLogsByUserId(userId, searchKeyword, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }
    /**
     * 응급정보 통계 조회
     *
     * 예)
     * GET /api/emergency/logs/count
     * GET /api/emergency/logs/count?centerId=1
     * GET /api/emergency/logs/count?hours=72
     */
    @GetMapping("/count")
    public ApiResponse<EmergencyCountResponse> getEmergencyCount(
            @RequestParam(required = false) Integer centerId,
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String emergencyTypeCd,
            @RequestParam(required = false) String severityCd,
            @RequestParam(required = false) String actionStatusCd,
            @RequestParam(required = false) String searchKeyword,
            @RequestParam(required = false) Integer hours
    ) {
        return ApiResponse.ok(
                emergencyService.getEmergencyCount(
                        centerId,
                        modelId,
                        userId,
                        emergencyTypeCd,
                        severityCd,
                        actionStatusCd,
                        searchKeyword,
                        hours
                )
        );
    }
    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @PostMapping
    public ResponseEntity<ApiResponse<EmergencyLogCommandResponse>> createEmergencyLog(
            @Valid @RequestBody EmergencyLogCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(emergencyService.createEmergencyLog(request)));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @PatchMapping("/{emergencyLogId}")
    public ApiResponse<EmergencyLogCommandResponse> updateEmergencyLog(
            @PathVariable Long emergencyLogId,
            @Valid @RequestBody EmergencyLogUpdateRequest request
    ) {
        return ApiResponse.ok(emergencyService.updateEmergencyLog(emergencyLogId, request));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @DeleteMapping("/{emergencyLogId}")
    public ApiResponse<Void> deleteEmergencyLog(
            @PathVariable Long emergencyLogId
    ) {
        emergencyService.deleteEmergencyLog(emergencyLogId);
        return ApiResponse.ok(null);
    }
    /**
     * 응급정보 수신 저장
     *
     * 예)
     * POST /api/emergency/logs/receive
     */
    @PostMapping("/receive")
    public ResponseEntity<ApiResponse<EmergencyLogReceiveResponse>> receiveEmergencyLog(
            @Valid @RequestBody EmergencyLogReceiveRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(emergencyService.receiveEmergencyLog(request)));
    }
}