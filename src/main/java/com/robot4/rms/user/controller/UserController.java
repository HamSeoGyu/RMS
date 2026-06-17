package com.robot4.rms.user.controller;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import com.robot4.rms.user.dto.*;
import com.robot4.rms.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import static com.robot4.rms.global.security.RoleExpressions.ADMIN_OR_MANAGEMENT_OR_CENTER;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/list")
    public ApiResponse<PageResponse<UserListResponse>> searchUsers(
            @RequestParam(required = false) String activeYn,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<UserListResponse> page = userService.searchUsers(
                activeYn,
                searchKeyword,
                pageable
        );

        return ApiResponse.ok(PageResponse.from(page));
    }

    @GetMapping("/detail/{userId}")
    public ApiResponse<UserDetailResponse> getUserDetail(
            @PathVariable Integer userId
    ) {
        return ApiResponse.ok(userService.getUserDetail(userId));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT_OR_CENTER)
    @PostMapping
    public ResponseEntity<ApiResponse<UserCommandResponse>> createUser(
            @Valid @RequestBody UserCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(userService.createUser(request)));
    }
    @PreAuthorize(ADMIN_OR_MANAGEMENT_OR_CENTER)
    @PatchMapping("/{userId}")
    public ApiResponse<UserCommandResponse> updateUser(
            @PathVariable Integer userId,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        return ApiResponse.ok(userService.updateUser(userId, request));
    }

    @PatchMapping("/activation/{userId}")
    public ApiResponse<Void> updateActivation(
            @PathVariable Integer userId,
            @Valid @RequestBody UserActivationUpdateRequest request
    ) {
        userService.updateActivation(userId, request);
        return ApiResponse.ok();
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT_OR_CENTER)
    @DeleteMapping("/{userId}")
    public ApiResponse<Void> deleteUser(
            @PathVariable Integer userId
    ) {
        userService.deleteUser(userId);
        return ApiResponse.ok();
    }
}