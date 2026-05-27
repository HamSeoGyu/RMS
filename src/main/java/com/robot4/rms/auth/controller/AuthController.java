package com.robot4.rms.auth.controller;

import com.robot4.rms.auth.dto.AuthMeResponse;
import com.robot4.rms.auth.dto.LoginRequest;
import com.robot4.rms.auth.dto.LoginResponse;
import com.robot4.rms.auth.dto.LogoutRequest;
import com.robot4.rms.auth.dto.RefreshTokenRequest;
import com.robot4.rms.auth.service.AuthService;
import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.security.LoginAccount;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpServletRequest
    ) {
        return ApiResponse.ok(authService.login(request, httpServletRequest));
    }

    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpServletRequest
    ) {
        return ApiResponse.ok(authService.refresh(request, httpServletRequest));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(
            @Valid @RequestBody LogoutRequest request
    ) {
        authService.logout(request);
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    public ApiResponse<AuthMeResponse> me(
            @AuthenticationPrincipal LoginAccount loginAccount
    ) {
        return ApiResponse.ok(
                new AuthMeResponse(
                        loginAccount.accountId(),
                        loginAccount.loginId(),
                        loginAccount.accountName(),
                        loginAccount.organizationTypeCd(),
                        loginAccount.organizationId(),
                        loginAccount.roleCd()
                )
        );
    }
}