package com.robot4.rms.rentalcompany.controller;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.rentalcompany.dto.*;
import com.robot4.rms.rentalcompany.service.RentalCompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rental-companies")
@RequiredArgsConstructor
public class RentalCompanyController {

    private final RentalCompanyService rentalCompanyService;

    @GetMapping("/list")
    public ResponseEntity<Page<RentalCompanyListResponse>> getList(
            @ModelAttribute RentalCompanySearchRequest request, Pageable pageable) {
        return ResponseEntity.ok(rentalCompanyService.getList(request, pageable));
    }

    @GetMapping("/detail/{rentalCompanyId}")
    public ResponseEntity<RentalCompanyDetailDto> getDetail(@PathVariable Integer rentalCompanyId) {
        return ResponseEntity.ok(rentalCompanyService.getDetail(rentalCompanyId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Integer>> create(@RequestBody RentalCompanyCreateRequest request) {
        return ResponseEntity.ok(rentalCompanyService.create(request));
    }

    @PatchMapping("/{rentalCompanyId}")
    public ResponseEntity<ApiResponse<Void>> update(
            @PathVariable Integer rentalCompanyId,
            @RequestBody RentalCompanyUpdateRequest request) {
        return ResponseEntity.ok(rentalCompanyService.update(rentalCompanyId, request));
    }

    @DeleteMapping("/{rentalCompanyId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer rentalCompanyId) {
        return ResponseEntity.ok(rentalCompanyService.delete(rentalCompanyId));
    }

    @PatchMapping("/activation/{rentalCompanyId}")
    public ResponseEntity<ApiResponse<Void>> updateActivation(
            @PathVariable Integer rentalCompanyId,
            @RequestBody ActivationUpdateRequest request) {
        return ResponseEntity.ok(rentalCompanyService.updateActivation(rentalCompanyId, request.activeYn()));
    }
}