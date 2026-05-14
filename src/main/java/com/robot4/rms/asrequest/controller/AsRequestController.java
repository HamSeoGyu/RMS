package com.robot4.rms.asrequest.controller;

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

    @PostMapping
    public ApiResponse<AsRequestCommandResponse> createAsRequest(
            @Valid @RequestBody AsRequestCreateRequest request
    ) {
        return ApiResponse.ok(asRequestService.createAsRequest(request));
    }

    @PatchMapping("/{asId}")
    public ApiResponse<AsRequestCommandResponse> updateAsRequest(
            @PathVariable Long asId,
            @Valid @RequestBody AsRequestUpdateRequest request
    ) {
        return ApiResponse.ok(asRequestService.updateAsRequest(asId, request));
    }

    @DeleteMapping("/{asId}")
    public ApiResponse<Void> deleteAsRequest(
            @PathVariable Long asId
    ) {
        asRequestService.deleteAsRequest(asId);
        return ApiResponse.ok();
    }
}