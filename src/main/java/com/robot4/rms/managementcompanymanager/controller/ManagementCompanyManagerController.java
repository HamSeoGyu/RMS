package com.robot4.rms.managementcompanymanager.controller;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.managementcompanymanager.dto.*;
import com.robot4.rms.managementcompanymanager.service.ManagementCompanyManagerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/management-company-managers")
@RequiredArgsConstructor
public class ManagementCompanyManagerController {

    private final ManagementCompanyManagerService managerService;

    @GetMapping("/list")
    public ResponseEntity<Page<ManagementCompanyManagerDto>> getList(
            @ModelAttribute ManagementCompanyManagerSearchRequest request, Pageable pageable) {
        return ResponseEntity.ok(managerService.getList(request, pageable));
    }

    @GetMapping("/detail/{managerId}")
    public ResponseEntity<ManagementCompanyManagerDetailDto> getDetail(@PathVariable Integer managerId) {
        return ResponseEntity.ok(managerService.getDetail(managerId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Integer>> create(@RequestBody ManagementCompanyManagerCreateRequest request) {
        return ResponseEntity.ok(managerService.create(request));
    }

    @PatchMapping("/{managerId}")
    public ResponseEntity<ApiResponse<Void>> update(
            @PathVariable Integer managerId,
            @RequestBody ManagementCompanyManagerUpdateRequest request) {
        return ResponseEntity.ok(managerService.update(managerId, request));
    }

    @DeleteMapping("/{managerId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer managerId) {
        return ResponseEntity.ok(managerService.delete(managerId));
    }

    @PatchMapping("/activation/{managerId}")
    public ResponseEntity<ApiResponse<Void>> updateActivation(
            @PathVariable Integer managerId,
            @RequestBody ActivationUpdateRequest request) {
        return ResponseEntity.ok(managerService.updateActivation(managerId, request.activeYn()));
    }
}