package com.robot4.rms.center.controller;

import com.robot4.rms.center.dto.ActivationUpdateRequest;
import com.robot4.rms.center.dto.CenterDetailResponse;
import com.robot4.rms.center.dto.CenterListResponse;
import com.robot4.rms.center.dto.CenterSaveRequest;
import com.robot4.rms.center.dto.CenterSearchRequest;
import com.robot4.rms.center.dto.CenterUpdateRequest;
import com.robot4.rms.center.service.CenterService;
import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/centers")
@RequiredArgsConstructor
public class CenterController {

    private final CenterService centerService;

    // 목록 조회
    @GetMapping("/list")
    public ApiResponse<PageResponse<CenterListResponse>> getList(
            @ModelAttribute CenterSearchRequest request,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<CenterListResponse> page = centerService.getCenterList(request, pageable);
        return ApiResponse.ok(PageResponse.from(page));
    }

    // 단건 상세 조회
    @GetMapping("/detail/{centerId}")
    public ApiResponse<CenterDetailResponse> getDetail(
            @PathVariable("centerId") Integer centerId
    ) {
        return ApiResponse.ok(centerService.getCenterDetail(centerId));
    }

    // 신규 등록
    @PostMapping
    public ApiResponse<Integer> create(
            @Valid @RequestBody CenterSaveRequest request
    ) {
        return centerService.createCenter(request);
    }

    // 정보 수정
    @PatchMapping("/{centerId}")
    public ApiResponse<Void> updateInfo(
            @PathVariable("centerId") Integer centerId,
            @Valid @RequestBody CenterUpdateRequest request
    ) {
        return centerService.updateCenter(centerId, request);
    }

    // 삭제
    @DeleteMapping("/{centerId}")
    public ApiResponse<Void> delete(
            @PathVariable("centerId") Integer centerId
    ) {
        return centerService.deleteCenter(centerId);
    }

    // 활성/비활성 변경
    @PatchMapping("/activation/{centerId}")
    public ApiResponse<Void> updateActivation(
            @PathVariable("centerId") Integer centerId,
            @Valid @RequestBody ActivationUpdateRequest request
    ) {
        return centerService.updateActivation(centerId, request);
    }
}