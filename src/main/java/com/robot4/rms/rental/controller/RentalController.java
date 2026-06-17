package com.robot4.rms.rental.controller;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import com.robot4.rms.rental.dto.RentalCenterCountResponse;
import com.robot4.rms.rental.dto.RentalCommandResponse;
import com.robot4.rms.rental.dto.RentalCreateRequest;
import com.robot4.rms.rental.dto.RentalHistoryResponse;
import com.robot4.rms.rental.dto.RentalListResponse;
import com.robot4.rms.rental.dto.RentalSearchCondition;
import com.robot4.rms.rental.dto.RentalUpdateRequest;
import com.robot4.rms.rental.service.RentalService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import static com.robot4.rms.global.security.RoleExpressions.ADMIN_OR_MANAGEMENT_OR_RENTAL;
import java.util.List;
import com.robot4.rms.rental.dto.RentalDetailResponse;
import com.robot4.rms.rental.dto.UserRentalStatusResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
@RestController
@RequestMapping("/api/device/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    /**
     * 디바이스 임대 현황 수량 조회
     *
     * 기존: GET /api/rentals/count/by-center
     * 변경: GET /api/device/rentals/count
     */
    @GetMapping("/count")
    public ApiResponse<List<RentalCenterCountResponse>> getRentalCountByCenter(
            @RequestParam(required = false) String searchKeyword
    ) {
        return ApiResponse.ok(rentalService.getRentalCountByCenter(searchKeyword));
    }

    /**
     * 디바이스 임대 현황 목록 조회
     *
     * 기존: GET /api/rentals
     * 변경: GET /api/device/rentals/list
     */
    @GetMapping("/list")
    public ApiResponse<PageResponse<RentalListResponse>> searchRentals(
            @RequestParam(required = false) Integer centerId,
            @RequestParam(required = false) String rentalStatusCd,
            @RequestParam(required = false) String approvalStatusCd,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        RentalSearchCondition condition = new RentalSearchCondition(
                centerId,
                rentalStatusCd,
                approvalStatusCd,
                searchKeyword
        );

        Page<RentalListResponse> page = rentalService.searchRentals(condition, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }

    /**
     * 임대 등록
     *
     * 기존: POST /api/rentals
     * 변경: POST /api/device/rentals
     */
    @PreAuthorize(ADMIN_OR_MANAGEMENT_OR_RENTAL)
    @PostMapping
    public ResponseEntity<ApiResponse<RentalCommandResponse>> createRental(
            @Valid @RequestBody RentalCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(rentalService.createRental(request)));
    }

    /**
     * 임대 수정
     *
     * 기존: PATCH /api/rentals/{rentalId}
     * 변경: PATCH /api/device/rentals/{rentalId}
     */
    @PreAuthorize(ADMIN_OR_MANAGEMENT_OR_RENTAL)
    @PatchMapping("/{rentalId}")
    public ApiResponse<RentalCommandResponse> updateRental(
            @PathVariable Long rentalId,
            @Valid @RequestBody RentalUpdateRequest request
    ) {
        return ApiResponse.ok(rentalService.updateRental(rentalId, request));
    }

    /**
     * 임대 삭제
     *
     * 기존: DELETE /api/rentals/{rentalId}
     * 변경: DELETE /api/device/rentals/{rentalId}
     */
    @PreAuthorize(ADMIN_OR_MANAGEMENT_OR_RENTAL)
    @DeleteMapping("/{rentalId}")
    public ApiResponse<Void> deleteRental(
            @PathVariable Long rentalId
    ) {
        rentalService.deleteRental(rentalId);
        return ApiResponse.ok();
    }

    /**
     * 신청자 클릭 시 임대 이력 Draw 조회
     *
     * 기존: GET /api/rentals/users/{userId}/history
     * 변경: GET /api/device/rentals/userid/{userId}
     */
    @GetMapping("/userid/{userId}")
    public ApiResponse<List<RentalHistoryResponse>> getUserRentalHistory(
            @PathVariable Integer userId
    ) {
        return ApiResponse.ok(rentalService.getUserRentalHistory(userId));
    }
    /**
     * 임대 상세 조회
     *
     * 예)
     * GET /api/device/rentals/detail/1
     */
    @GetMapping("/detail/{rentalId}")
    public ApiResponse<RentalDetailResponse> getRentalDetail(
            @PathVariable Long rentalId
    ) {
        return ApiResponse.ok(rentalService.getRentalDetail(rentalId));
    }
    /**
     * 사용자 렌탈 현재 상태 모니터링
     *
     * 예)
     * GET /api/device/rentals/status/userid/1?page=0&size=20
     */
    @GetMapping("/status/userid/{userId}")
    public ApiResponse<PageResponse<UserRentalStatusResponse>> getUserRentalStatuses(
            @PathVariable Integer userId,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<UserRentalStatusResponse> page =
                rentalService.getUserRentalStatuses(userId, searchKeyword, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }
}