package com.robot4.rms.centermanager.controller;

import com.robot4.rms.center.dto.ActivationUpdateRequest;
import com.robot4.rms.centermanager.dto.*;
import com.robot4.rms.centermanager.service.CenterManagerService;
import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/center-managers")
@RequiredArgsConstructor
public class CenterManagerController {

    private final CenterManagerService managerService;

    @GetMapping("/list")
    public ApiResponse<PageResponse<CenterManagerListResponse>> getList(
            @ModelAttribute CenterManagerSearchRequest request,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<CenterManagerListResponse> page = managerService.getList(request, pageable);
        return ApiResponse.ok(PageResponse.from(page));
    }

    @GetMapping("/detail/{managerId}")
    public ApiResponse<CenterManagerDetailDto> getDetail(@PathVariable Integer managerId) {
        return ApiResponse.ok(managerService.getDetail(managerId));
    }

    @PostMapping
    public ApiResponse<Integer> create(@RequestBody CenterManagerCreateRequest request) {
        return managerService.create(request);
    }

    @PatchMapping("/{managerId}")
    public ApiResponse<Void> update(
            @PathVariable Integer managerId,
            @RequestBody CenterManagerUpdateRequest request
    ) {
        return managerService.update(managerId, request);
    }

    @DeleteMapping("/{managerId}")
    public ApiResponse<Void> delete(@PathVariable Integer managerId) {
        return managerService.delete(managerId);
    }

    @PatchMapping("/activation/{managerId}")
    public ApiResponse<Void> updateActivation(
            @PathVariable Integer managerId,
            @RequestBody ActivationUpdateRequest request
    ) {
        return managerService.updateActivation(managerId, request.activeYn());
    }
}
