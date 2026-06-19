package com.robot4.rms.asrequest.controller;

import com.robot4.rms.asrequest.dto.AsCountByCenterResponse;
import com.robot4.rms.asrequest.dto.AsHistoryResponse;
import com.robot4.rms.asrequest.dto.AsRequestCommandResponse;
import com.robot4.rms.asrequest.dto.AsRequestCreateRequest;
import com.robot4.rms.asrequest.dto.AsRequestDetailResponse;
import com.robot4.rms.asrequest.dto.AsRequestListResponse;
import com.robot4.rms.asrequest.dto.AsRequestSearchCondition;
import com.robot4.rms.asrequest.dto.AsRequestUpdateRequest;
import com.robot4.rms.asrequest.service.AsRequestService;
import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

import static com.robot4.rms.global.security.RoleExpressions.ADMIN_OR_MANAGEMENT_OR_CENTER;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
@RestController
@RequestMapping("/api/device/as")
@RequiredArgsConstructor
public class AsRequestController {

    private final AsRequestService asRequestService;

    @GetMapping("/list")
    public ApiResponse<PageResponse<AsRequestListResponse>> searchAsRequests(
            @ModelAttribute AsRequestSearchCondition condition,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<AsRequestListResponse> page = asRequestService.searchAsRequests(condition, pageable);
        return ApiResponse.ok(PageResponse.from(page));
    }

    /**
     * PDF 4페이지 좌측 패널: 지점별 (출고/AS총횟수/AS접수/AS진행) 수량.
     * 첫 행은 centerId=null, centerName="전체" 합계.
     */
    @GetMapping("/count/by-center")
    public ApiResponse<List<AsCountByCenterResponse>> getAsCountByCenter(
            @RequestParam(required = false) String searchKeyword
    ) {
        return ApiResponse.ok(asRequestService.getAsCountByCenter(searchKeyword));
    }

    @GetMapping("/detail/{asId}")
    public ApiResponse<AsRequestDetailResponse> getAsRequestDetail(
            @PathVariable Long asId
    ) {
        return ApiResponse.ok(asRequestService.getAsRequestDetail(asId));
    }

    @GetMapping("/deviceid/{deviceId}")
    public ApiResponse<List<AsHistoryResponse>> getAsHistoryByDeviceId(
            @PathVariable Integer deviceId
    ) {
        return ApiResponse.ok(asRequestService.getAsHistoryByDeviceId(deviceId));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT_OR_CENTER)
    @PostMapping
    public ResponseEntity<ApiResponse<AsRequestCommandResponse>> createAsRequest(
            @Valid @RequestBody AsRequestCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(asRequestService.createAsRequest(request)));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT_OR_CENTER)
    @PatchMapping("/{asId}")
    public ApiResponse<AsRequestCommandResponse> updateAsRequest(
            @PathVariable Long asId,
            @Valid @RequestBody AsRequestUpdateRequest request
    ) {
        return ApiResponse.ok(asRequestService.updateAsRequest(asId, request));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT_OR_CENTER)
    @DeleteMapping("/{asId}")
    public ApiResponse<Void> deleteAsRequest(
            @PathVariable Long asId
    ) {
        asRequestService.deleteAsRequest(asId);
        return ApiResponse.ok();
    }
}