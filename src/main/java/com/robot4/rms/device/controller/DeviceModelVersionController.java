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

    @PostMapping
    public ApiResponse<DeviceModelVersionCommandResponse> createDeviceModelVersion(
            @Valid @RequestBody DeviceModelVersionCreateRequest request
    ) {
        return ApiResponse.ok(deviceModelVersionService.createDeviceModelVersion(request));
    }

    @PatchMapping("/{modelVersionId}")
    public ApiResponse<DeviceModelVersionCommandResponse> updateDeviceModelVersion(
            @PathVariable Integer modelVersionId,
            @Valid @RequestBody DeviceModelVersionUpdateRequest request
    ) {
        return ApiResponse.ok(deviceModelVersionService.updateDeviceModelVersion(modelVersionId, request));
    }

    @DeleteMapping("/{modelVersionId}")
    public ApiResponse<Void> deleteDeviceModelVersion(
            @PathVariable Integer modelVersionId
    ) {
        deviceModelVersionService.deleteDeviceModelVersion(modelVersionId);
        return ApiResponse.ok();
    }
}