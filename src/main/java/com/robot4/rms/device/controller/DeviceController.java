package com.robot4.rms.device.controller;

import com.robot4.rms.asrequest.dto.AsHistoryResponse;
import com.robot4.rms.device.dto.*;
import com.robot4.rms.device.service.DeviceModelService;
import com.robot4.rms.device.service.DeviceModelVersionService;
import com.robot4.rms.device.service.DeviceService;
import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/device")
public class DeviceController {

    private final DeviceService deviceService;
    private final DeviceModelService deviceModelService;
    private final DeviceModelVersionService deviceModelVersionService;

    public DeviceController(
            DeviceService deviceService,
            DeviceModelService deviceModelService,
            DeviceModelVersionService deviceModelVersionService
    ) {
        this.deviceService = deviceService;
        this.deviceModelService = deviceModelService;
        this.deviceModelVersionService = deviceModelVersionService;
    }

    @GetMapping("/count")
    public ApiResponse<DeviceCountResponse> getDeviceCount(
            @RequestParam(required = false) Integer centerId,
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false) String deviceStatusCd,
            @RequestParam(required = false) String rentalAvailabilityCd,
            @RequestParam(required = false) String searchKeyword
    ) {
        DeviceSearchCondition condition = new DeviceSearchCondition(
                centerId,
                modelId,
                deviceStatusCd,
                rentalAvailabilityCd,
                searchKeyword
        );

        return ApiResponse.ok(deviceService.getDeviceCount(condition));
    }

    @GetMapping("/count/by-status")
    public ApiResponse<List<DeviceStatusCountResponse>> getDeviceCountByStatus(
            @RequestParam(required = false) Integer centerId,
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false) String rentalAvailabilityCd,
            @RequestParam(required = false) String searchKeyword
    ) {
        DeviceSearchCondition condition = new DeviceSearchCondition(
                centerId,
                modelId,
                null,
                rentalAvailabilityCd,
                searchKeyword
        );

        return ApiResponse.ok(deviceService.getDeviceCountByStatus(condition));
    }

    @GetMapping("/count/by-center")
    public ApiResponse<List<DeviceCenterCountResponse>> getDeviceCountByCenter(
            @RequestParam(required = false) String searchKeyword
    ) {
        return ApiResponse.ok(deviceService.getDeviceCountByCenter(searchKeyword));
    }

    @GetMapping("/list")
    public ApiResponse<PageResponse<DeviceListResponse>> searchDevices(
            @RequestParam(required = false) Integer centerId,
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false) String deviceStatusCd,
            @RequestParam(required = false) String rentalAvailabilityCd,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        DeviceSearchCondition condition = new DeviceSearchCondition(
                centerId,
                modelId,
                deviceStatusCd,
                rentalAvailabilityCd,
                searchKeyword
        );

        Page<DeviceListResponse> page = deviceService.searchDevices(condition, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }

    @GetMapping("/detail/{deviceId}")
    public ApiResponse<DeviceDetailResponse> getDeviceDetail(
            @PathVariable Integer deviceId
    ) {
        return ApiResponse.ok(deviceService.getDeviceDetail(deviceId));
    }

    @PostMapping
    public ApiResponse<DeviceCommandResponse> createDevice(
            @Valid @RequestBody DeviceCreateRequest request
    ) {
        return ApiResponse.ok(deviceService.createDevice(request));
    }

    @PatchMapping("/{deviceId}")
    public ApiResponse<DeviceCommandResponse> updateDevice(
            @PathVariable Integer deviceId,
            @Valid @RequestBody DeviceUpdateRequest request
    ) {
        return ApiResponse.ok(deviceService.updateDevice(deviceId, request));
    }

    @DeleteMapping("/{deviceId}")
    public ApiResponse<Void> deleteDevice(
            @PathVariable Integer deviceId
    ) {
        deviceService.deleteDevice(deviceId);
        return ApiResponse.ok();
    }

    @GetMapping("/models/list")
    public ApiResponse<PageResponse<DeviceModelListResponse>> searchDeviceModels(
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<DeviceModelListResponse> page =
                deviceModelService.searchDeviceModels(searchKeyword, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }

    @GetMapping("/models/detail/{modelId}")
    public ApiResponse<DeviceModelDetailResponse> getDeviceModelDetail(
            @PathVariable Integer modelId
    ) {
        return ApiResponse.ok(deviceModelService.getDeviceModelDetail(modelId));
    }

    @PostMapping("/models")
    public ApiResponse<DeviceModelCommandResponse> createDeviceModel(
            @Valid @RequestBody DeviceModelCreateRequest request
    ) {
        return ApiResponse.ok(deviceModelService.createDeviceModel(request));
    }

    @PatchMapping("/models/{modelId}")
    public ApiResponse<DeviceModelCommandResponse> updateDeviceModel(
            @PathVariable Integer modelId,
            @Valid @RequestBody DeviceModelUpdateRequest request
    ) {
        return ApiResponse.ok(deviceModelService.updateDeviceModel(modelId, request));
    }

    @DeleteMapping("/models/{modelId}")
    public ApiResponse<Void> deleteDeviceModel(
            @PathVariable Integer modelId
    ) {
        deviceModelService.deleteDeviceModel(modelId);
        return ApiResponse.ok();
    }

    @GetMapping("/model-versions/list")
    public ApiResponse<PageResponse<DeviceModelVersionListResponse>> searchDeviceModelVersions(
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<DeviceModelVersionListResponse> page =
                deviceModelVersionService.searchDeviceModelVersions(modelId, searchKeyword, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }

    @GetMapping("/model-versions/detail/{modelVersionId}")
    public ApiResponse<DeviceModelVersionListResponse> getDeviceModelVersionDetail(
            @PathVariable Integer modelVersionId
    ) {
        return ApiResponse.ok(deviceModelVersionService.getDeviceModelVersionDetail(modelVersionId));
    }

    @PostMapping("/model-versions")
    public ApiResponse<DeviceModelVersionCommandResponse> createDeviceModelVersion(
            @Valid @RequestBody DeviceModelVersionCreateRequest request
    ) {
        return ApiResponse.ok(deviceModelVersionService.createDeviceModelVersion(request));
    }

    @PatchMapping("/model-versions/{modelVersionId}")
    public ApiResponse<DeviceModelVersionCommandResponse> updateDeviceModelVersion(
            @PathVariable Integer modelVersionId,
            @Valid @RequestBody DeviceModelVersionUpdateRequest request
    ) {
        return ApiResponse.ok(deviceModelVersionService.updateDeviceModelVersion(modelVersionId, request));
    }

    @DeleteMapping("/model-versions/{modelVersionId}")
    public ApiResponse<Void> deleteDeviceModelVersion(
            @PathVariable Integer modelVersionId
    ) {
        deviceModelVersionService.deleteDeviceModelVersion(modelVersionId);
        return ApiResponse.ok();
    }

    @GetMapping("/as/deviceid/{deviceId}")
    public ApiResponse<List<AsHistoryResponse>> getDeviceAsHistory(
            @PathVariable Integer deviceId
    ) {
        return ApiResponse.ok(deviceService.getDeviceAsHistory(deviceId));
    }
}