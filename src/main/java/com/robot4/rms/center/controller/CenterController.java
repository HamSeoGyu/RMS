package com.robot4.rms.center.controller;

import com.robot4.rms.center.dto.*;
import com.robot4.rms.center.service.CenterService;
import com.robot4.rms.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/centers")
@RequiredArgsConstructor
public class CenterController {

    private final CenterService centerService;

    // 목록 조회
    @GetMapping("/list")
    public ResponseEntity<Page<CenterListResponse>> getList(@ModelAttribute CenterSearchRequest request, Pageable pageable) {
        return ResponseEntity.ok(centerService.getCenterList(request, pageable));
    }

    // 단건 상세 조회
    @GetMapping("/detail/{centerId}")
    public ResponseEntity<CenterDetailResponse> getDetail(@PathVariable("centerId") Integer centerId) {
        return ResponseEntity.ok(centerService.getCenterDetail(centerId));
    }

    // 신규 등록
    @PostMapping
    public ResponseEntity<ApiResponse<Integer>> create(@RequestBody CenterSaveRequest request) {
        return ResponseEntity.ok(centerService.createCenter(request));
    }

    // 정보 수정
    @PatchMapping("/{centerId}")
    public ResponseEntity<ApiResponse<Void>> updateInfo(
            @PathVariable("centerId") Integer centerId,
            @RequestBody CenterUpdateRequest request) {
        return ResponseEntity.ok(centerService.updateCenter(centerId, request));
    }

    // 삭제
    @DeleteMapping("/{centerId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable("centerId") Integer centerId) {
        return ResponseEntity.ok(centerService.deleteCenter(centerId));
    }

    // 활성/비활성 변경
    @PatchMapping("/activation/{centerId}")
    public ResponseEntity<ApiResponse<Void>> updateActivation(
            @PathVariable("centerId") Integer centerId,
            @RequestBody ActivationUpdateRequest request) {
        return ResponseEntity.ok(centerService.updateActivation(centerId, request));
    }
}