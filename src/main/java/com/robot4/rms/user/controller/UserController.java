package com.robot4.rms.user.controller;

import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import com.robot4.rms.user.dto.UserActivationUpdateRequest;
import com.robot4.rms.user.dto.UserCommandResponse;
import com.robot4.rms.user.dto.UserCreateRequest;
import com.robot4.rms.user.dto.UserDetailResponse;
import com.robot4.rms.user.dto.UserListResponse;
import com.robot4.rms.user.dto.UserUpdateRequest;
import com.robot4.rms.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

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

    @PostMapping
    public ApiResponse<UserCommandResponse> createUser(
            @Valid @RequestBody UserCreateRequest request
    ) {
        return ApiResponse.ok(userService.createUser(request));
    }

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

    @DeleteMapping("/{userId}")
    public ApiResponse<Void> deleteUser(
            @PathVariable Integer userId
    ) {
        userService.deleteUser(userId);
        return ApiResponse.ok();
    }
}