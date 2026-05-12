package com.robot4.rms.code.controller;

import com.robot4.rms.code.dto.CodeDetailResponse;
import com.robot4.rms.code.dto.CodeGroupResponse;
import com.robot4.rms.code.service.CodeService;
import com.robot4.rms.global.response.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/codes")
public class CodeController {

    private final CodeService codeService;

    public CodeController(CodeService codeService) {
        this.codeService = codeService;
    }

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
            @RequestParam String codeGroupCd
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
}