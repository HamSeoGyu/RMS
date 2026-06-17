package com.robot4.rms.code.controller;

import com.robot4.rms.code.dto.CodeDetailResponse;
import com.robot4.rms.code.dto.CodeGroupResponse;
import com.robot4.rms.code.service.CodeService;
import com.robot4.rms.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.robot4.rms.code.dto.CodeDetailCommandResponse;
import com.robot4.rms.code.dto.CodeDetailCreateRequest;
import com.robot4.rms.code.dto.CodeDetailUpdateRequest;
import com.robot4.rms.code.dto.CodeGroupCommandResponse;
import com.robot4.rms.code.dto.CodeGroupCreateRequest;
import com.robot4.rms.code.dto.CodeGroupUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;

import static com.robot4.rms.global.security.RoleExpressions.ADMIN;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
@RestController
@RequestMapping("/api/codes")
@RequiredArgsConstructor
public class CodeController {

    private final CodeService codeService;

    /**
     * 공통코드 그룹 목록 조회
     *
     * 기존: GET /api/codes
     * 변경: GET /api/codes/groups/list
     */
    @GetMapping("/groups/list")
    public ApiResponse<List<CodeGroupResponse>> getCodeGroups() {
        return ApiResponse.ok(codeService.getCodeGroups());
    }

    /**
     * 공통코드 상세 목록 조회
     *
     * 최신 명세서용:
     * GET /api/codes/details/list?codeGroupCd=DEVICE_STATUS
     */
    @GetMapping("/details/list")
    public ApiResponse<List<CodeDetailResponse>> getCodeDetailsByQueryParam(
            @RequestParam(required = false) String codeGroupCd
    ) {
        return ApiResponse.ok(codeService.getCodeDetails(codeGroupCd));
    }

    /**
     * 프론트 편의용 간편 조회 API
     *
     * 유지:
     * GET /api/codes/DEVICE_STATUS
     */
    @GetMapping("/{codeGroupCd}")
    public ApiResponse<List<CodeDetailResponse>> getCodeDetails(
            @PathVariable String codeGroupCd
    ) {
        return ApiResponse.ok(codeService.getCodeDetails(codeGroupCd));
    }

    @PreAuthorize(ADMIN)
    @PostMapping("/groups")
    public ResponseEntity<ApiResponse<CodeGroupCommandResponse>> createCodeGroup(
            @Valid @RequestBody CodeGroupCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(codeService.createCodeGroup(request)));
    }

    @PreAuthorize(ADMIN)
    @PatchMapping("/groups/{codeId}")
    public ApiResponse<CodeGroupCommandResponse> updateCodeGroup(
            @PathVariable Integer codeId,
            @Valid @RequestBody CodeGroupUpdateRequest request
    ) {
        return ApiResponse.ok(codeService.updateCodeGroup(codeId, request));
    }

    @PreAuthorize(ADMIN)
    @DeleteMapping("/groups/{codeId}")
    public ApiResponse<Void> deleteCodeGroup(
            @PathVariable Integer codeId
    ) {
        codeService.deleteCodeGroup(codeId);
        return ApiResponse.ok();
    }

    @PreAuthorize(ADMIN)
    @PostMapping("/details")
    public ResponseEntity<ApiResponse<CodeDetailCommandResponse>> createCodeDetail(
            @Valid @RequestBody CodeDetailCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(codeService.createCodeDetail(request)));
    }

    @PreAuthorize(ADMIN)
    @PatchMapping("/details/{codeDtlId}")
    public ApiResponse<CodeDetailCommandResponse> updateCodeDetail(
            @PathVariable Integer codeDtlId,
            @Valid @RequestBody CodeDetailUpdateRequest request
    ) {
        return ApiResponse.ok(codeService.updateCodeDetail(codeDtlId, request));
    }

    @PreAuthorize(ADMIN)
    @DeleteMapping("/details/{codeDtlId}")
    public ApiResponse<Void> deleteCodeDetail(
            @PathVariable Integer codeDtlId
    ) {
        codeService.deleteCodeDetail(codeDtlId);
        return ApiResponse.ok();
    }
}