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

    @PostMapping
    public ApiResponse<DeviceModelCommandResponse> createDeviceModel(
            @Valid @RequestBody DeviceModelCreateRequest request
    ) {
        return ApiResponse.ok(deviceModelService.createDeviceModel(request));
    }

    @PatchMapping("/{modelId}")
    public ApiResponse<DeviceModelCommandResponse> updateDeviceModel(
            @PathVariable Integer modelId,
            @Valid @RequestBody DeviceModelUpdateRequest request
    ) {
        return ApiResponse.ok(deviceModelService.updateDeviceModel(modelId, request));
    }

    @DeleteMapping("/{modelId}")
    public ApiResponse<Void> deleteDeviceModel(
            @PathVariable Integer modelId
    ) {
        deviceModelService.deleteDeviceModel(modelId);
        return ApiResponse.ok();
    }
}