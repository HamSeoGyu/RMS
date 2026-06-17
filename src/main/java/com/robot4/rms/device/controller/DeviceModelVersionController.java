package com.robot4.rms.device.controller;

import com.robot4.rms.device.dto.DeviceModelVersionCommandResponse;
import com.robot4.rms.device.dto.DeviceModelVersionCreateRequest;
import com.robot4.rms.device.dto.DeviceModelVersionListResponse;
import com.robot4.rms.device.dto.DeviceModelVersionUpdateRequest;
import com.robot4.rms.device.service.DeviceModelVersionService;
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
@RequestMapping("/api/device/model-versions")
@RequiredArgsConstructor
public class DeviceModelVersionController {

    private final DeviceModelVersionService deviceModelVersionService;

    @GetMapping("/list")
    public ApiResponse<PageResponse<DeviceModelVersionListResponse>> searchDeviceModelVersions(
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<DeviceModelVersionListResponse> page =
                deviceModelVersionService.searchDeviceModelVersions(modelId, searchKeyword, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }

    @GetMapping("/detail/{modelVersionId}")
    public ApiResponse<DeviceModelVersionListResponse> getDeviceModelVersionDetail(
            @PathVariable Integer modelVersionId
    ) {
        return ApiResponse.ok(deviceModelVersionService.getDeviceModelVersionDetail(modelVersionId));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @PostMapping
    public ResponseEntity<ApiResponse<DeviceModelVersionCommandResponse>> createDeviceModelVersion(
            @Valid @RequestBody DeviceModelVersionCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(deviceModelVersionService.createDeviceModelVersion(request)));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @PatchMapping("/{modelVersionId}")
    public ApiResponse<DeviceModelVersionCommandResponse> updateDeviceModelVersion(
            @PathVariable Integer modelVersionId,
            @Valid @RequestBody DeviceModelVersionUpdateRequest request
    ) {
        return ApiResponse.ok(deviceModelVersionService.updateDeviceModelVersion(modelVersionId, request));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @DeleteMapping("/{modelVersionId}")
    public ApiResponse<Void> deleteDeviceModelVersion(
            @PathVariable Integer modelVersionId
    ) {
        deviceModelVersionService.deleteDeviceModelVersion(modelVersionId);
        return ApiResponse.ok();
    }
}