package com.robot4.rms.auth.controller;

import com.robot4.rms.auth.dto.AuthMeResponse;
import com.robot4.rms.auth.dto.LoginRequest;
import com.robot4.rms.auth.dto.LoginResponse;
import com.robot4.rms.auth.service.AuthService;
import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.security.LoginAccount;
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
            @Valid @RequestBody LoginRequest request
    ) {
        return ApiResponse.ok(authService.login(request));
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