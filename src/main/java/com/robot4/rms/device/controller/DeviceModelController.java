package com.robot4.rms.device.controller;

import com.robot4.rms.device.dto.DeviceModelCommandResponse;
import com.robot4.rms.device.dto.DeviceModelCreateRequest;
import com.robot4.rms.device.dto.DeviceModelDetailResponse;
import com.robot4.rms.device.dto.DeviceModelListResponse;
import com.robot4.rms.device.dto.DeviceModelUpdateRequest;
import com.robot4.rms.device.service.DeviceModelService;
import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import static com.robot4.rms.global.security.RoleExpressions.ADMIN_OR_MANAGEMENT;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
@RestController
@RequestMapping("/api/device/models")
@RequiredArgsConstructor
public class DeviceModelController {

    private final DeviceModelService deviceModelService;

    @GetMapping("/list")
    public ApiResponse<PageResponse<DeviceModelListResponse>> searchDeviceModels(
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<DeviceModelListResponse> page =
                deviceModelService.searchDeviceModels(searchKeyword, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }

    @GetMapping("/detail/{modelId}")
    public ApiResponse<DeviceModelDetailResponse> getDeviceModelDetail(
            @PathVariable Integer modelId
    ) {
        return ApiResponse.ok(deviceModelService.getDeviceModelDetail(modelId));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @PostMapping
    public ResponseEntity<ApiResponse<DeviceModelCommandResponse>> createDeviceModel(
            @Valid @RequestBody DeviceModelCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(deviceModelService.createDeviceModel(request)));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @PatchMapping("/{modelId}")
    public ApiResponse<DeviceModelCommandResponse> updateDeviceModel(
            @PathVariable Integer modelId,
            @Valid @RequestBody DeviceModelUpdateRequest request
    ) {
        return ApiResponse.ok(deviceModelService.updateDeviceModel(modelId, request));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @DeleteMapping("/{modelId}")
    public ApiResponse<Void> deleteDeviceModel(
            @PathVariable Integer modelId
    ) {
        deviceModelService.deleteDeviceModel(modelId);
        return ApiResponse.ok();
    }
}