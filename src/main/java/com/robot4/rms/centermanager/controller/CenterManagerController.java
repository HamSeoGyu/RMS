package com.robot4.rms.centermanager.controller;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.centermanager.dto.*;
import com.robot4.rms.centermanager.service.CenterManagerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/center-managers")
@RequiredArgsConstructor
public class CenterManagerController {

    private final CenterManagerService centerManagerService;

    @GetMapping("/list")
    public ResponseEntity<Page<CenterManagerListResponse>> getList(
            @ModelAttribute CenterManagerSearchRequest request, Pageable pageable) {
        return ResponseEntity.ok(centerManagerService.getList(request, pageable));
    }

    @GetMapping("/detail/{managerId}")
    public ResponseEntity<CenterManagerDetailDto> getDetail(@PathVariable Integer managerId) {
        return ResponseEntity.ok(centerManagerService.getDetail(managerId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Integer>> create(@RequestBody CenterManagerSaveRequest request) {
        return ResponseEntity.ok(centerManagerService.create(request));
    }

    @PatchMapping("/{managerId}")
    public ResponseEntity<ApiResponse<Void>> update(
            @PathVariable Integer managerId,
            @RequestBody CenterManagerUpdateRequest request) {
        return ResponseEntity.ok(centerManagerService.update(managerId, request));
    }

    @DeleteMapping("/{managerId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer managerId) {
        return ResponseEntity.ok(centerManagerService.delete(managerId));
    }

    @PatchMapping("/activation/{managerId}")
    public ResponseEntity<ApiResponse<Void>> updateActivation(
            @PathVariable Integer managerId,
            @RequestBody ActivationUpdateRequest request) {
        return ResponseEntity.ok(centerManagerService.updateActivation(managerId, request.activeYn()));
    }
}