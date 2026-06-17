package com.robot4.rms.managementcompany.controller;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.managementcompany.dto.*;
import com.robot4.rms.managementcompany.service.ManagementCompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/management-companies")
@RequiredArgsConstructor
public class ManagementCompanyController {

    private final ManagementCompanyService managementCompanyService;

    @GetMapping("/list")
    public ResponseEntity<Page<ManagementCompanyListResponse>> getList(
            @ModelAttribute ManagementCompanySearchRequest request, Pageable pageable) {
        return ResponseEntity.ok(managementCompanyService.getList(request, pageable));
    }

    @GetMapping("/detail/{managementCompanyId}")
    public ResponseEntity<ManagementCompanyDetailDto> getDetail(@PathVariable Integer managementCompanyId) {
        return ResponseEntity.ok(managementCompanyService.getDetail(managementCompanyId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Integer>> create(@RequestBody ManagementCompanyCreateRequest request) {
        return ResponseEntity.ok(managementCompanyService.create(request));
    }

    @PatchMapping("/{managementCompanyId}")
    public ResponseEntity<ApiResponse<Void>> update(
            @PathVariable Integer managementCompanyId,
            @RequestBody ManagementCompanyUpdateRequest request) {
        return ResponseEntity.ok(managementCompanyService.update(managementCompanyId, request));
    }

    @DeleteMapping("/{managementCompanyId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer managementCompanyId) {
        return ResponseEntity.ok(managementCompanyService.delete(managementCompanyId));
    }

    @PatchMapping("/activation/{managementCompanyId}")
    public ResponseEntity<ApiResponse<Void>> updateActivation(
            @PathVariable Integer managementCompanyId,
            @RequestBody ActivationUpdateRequest request) {
        return ResponseEntity.ok(managementCompanyService.updateActivation(managementCompanyId, request.activeYn()));
    }
}