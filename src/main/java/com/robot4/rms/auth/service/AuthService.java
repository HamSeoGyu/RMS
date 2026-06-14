package com.robot4.rms.auth.service;

import com.robot4.rms.account.entity.AccountUser;
import com.robot4.rms.account.repository.AccountUserRepository;
import com.robot4.rms.auth.dto.LoginRequest;
import com.robot4.rms.auth.dto.LoginResponse;
import com.robot4.rms.auth.dto.LogoutRequest;
import com.robot4.rms.auth.dto.RefreshTokenRequest;
import com.robot4.rms.auth.entity.RefreshToken;
import com.robot4.rms.auth.repository.RefreshTokenRepository;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import com.robot4.rms.global.security.JwtTokenProvider;
import com.robot4.rms.global.security.SecurityEventLogger;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static com.robot4.rms.global.util.TextUtils.requireText;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final AccountUserRepository accountUserRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final SecurityEventLogger securityEventLogger;
    private final LoginFailureService loginFailureService;

    @Transactional
    public LoginResponse login(
            LoginRequest request,
            HttpServletRequest httpServletRequest
    ) {
        String loginId = requireText(request.loginId(), "로그인 아이디는 필수입니다.");
        String password = requireText(request.password(), "비밀번호는 필수입니다.");
        String clientIp = getClientIp(httpServletRequest);

        AccountUser accountUser = accountUserRepository
                .findByLoginIdAndDeletedYnAndActiveYn(loginId, "N", "Y")
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_LOGIN));

        if (!"N".equals(accountUser.getLockedYn())) {
            securityEventLogger.accountLocked(loginId, clientIp);
            throw new BusinessException(ErrorCode.ACCOUNT_LOCKED);
        }

        if (!passwordEncoder.matches(password, accountUser.getPasswordHash())) {
            // A01: REQUIRES_NEW 별도 트랜잭션으로 저장 — login() 롤백과 무관하게 커밋됨
            loginFailureService.recordFailure(accountUser.getAccountId());
            securityEventLogger.loginFailed(loginId, clientIp, accountUser.getFailedLoginCount() + 1);

            // 잠금 여부는 DB 기준으로 다시 확인
            AccountUser fresh = accountUserRepository
                    .findByLoginIdAndDeletedYnAndActiveYn(loginId, "N", "Y")
                    .orElse(accountUser);
            if (!"N".equals(fresh.getLockedYn())) {
                securityEventLogger.accountLocked(loginId, clientIp);
            }

            throw new BusinessException(ErrorCode.INVALID_LOGIN);
        }

        accountUser.updateLastLoginAt();
        securityEventLogger.loginSuccess(loginId, clientIp);

        refreshTokenRepository.revokeActiveTokensByAccountId(
                accountUser.getAccountId(),
                LocalDateTime.now()
        );

        String accessToken = jwtTokenProvider.createAccessToken(accountUser);
        String refreshTokenValue = jwtTokenProvider.createRefreshToken(accountUser);

        RefreshToken refreshToken = RefreshToken.create(
                accountUser.getAccountId(),
                refreshTokenValue,
                jwtTokenProvider.getExpiration(refreshTokenValue),
                getClientIp(httpServletRequest),
                getUserAgent(httpServletRequest)
        );

        refreshTokenRepository.save(refreshToken);

        return toLoginResponse(
                accountUser,
                accessToken,
                refreshTokenValue
        );
    }

    @Transactional
    public LoginResponse refresh(
            RefreshTokenRequest request,
            HttpServletRequest httpServletRequest
    ) {
        String refreshTokenValue = requireText(
                request.refreshToken(),
                "refreshToken은 필수입니다."
        );

        if (!jwtTokenProvider.validateRefreshToken(refreshTokenValue)) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }

        RefreshToken savedRefreshToken = refreshTokenRepository
                .findByRefreshTokenValueAndDeletedYnAndActiveYn(
                        refreshTokenValue,
                        "N",
                        "Y"
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));

        if (savedRefreshToken.isRevoked() || savedRefreshToken.isExpired()) {
            // A09: Refresh Token 재사용 시도 — 토큰 탈취 가능성 경고
            securityEventLogger.refreshTokenReused(
                    jwtTokenProvider.getAccountId(refreshTokenValue),
                    getClientIp(httpServletRequest)
            );
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }

        Long accountId = jwtTokenProvider.getAccountId(refreshTokenValue);

        if (!savedRefreshToken.getAccountId().equals(accountId)) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }

        AccountUser accountUser = accountUserRepository.findById(accountId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));

        validateUsableAccount(accountUser);

        savedRefreshToken.markUsed();
        savedRefreshToken.revoke();

        String newAccessToken = jwtTokenProvider.createAccessToken(accountUser);
        String newRefreshTokenValue = jwtTokenProvider.createRefreshToken(accountUser);

        RefreshToken newRefreshToken = RefreshToken.create(
                accountUser.getAccountId(),
                newRefreshTokenValue,
                jwtTokenProvider.getExpiration(newRefreshTokenValue),
                getClientIp(httpServletRequest),
                getUserAgent(httpServletRequest)
        );

        refreshTokenRepository.save(newRefreshToken);

        return toLoginResponse(
                accountUser,
                newAccessToken,
                newRefreshTokenValue
        );
    }

    @Transactional
    public void logout(LogoutRequest request) {
        String refreshTokenValue = requireText(
                request.refreshToken(),
                "refreshToken은 필수입니다."
        );

        RefreshToken refreshToken = refreshTokenRepository
                .findByRefreshTokenValueAndDeletedYnAndActiveYn(
                        refreshTokenValue,
                        "N",
                        "Y"
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));

        if (!refreshToken.isRevoked()) {
            refreshToken.revoke();
        }
    }

    private LoginResponse toLoginResponse(
            AccountUser accountUser,
            String accessToken,
            String refreshToken
    ) {
        return new LoginResponse(
                accessToken,
                refreshToken,
                "Bearer",
                accountUser.getAccountId(),
                accountUser.getLoginId(),
                accountUser.getAccountName(),
                accountUser.getOrganizationTypeCd(),
                accountUser.getOrganizationId(),
                accountUser.getRoleCd()
        );
    }

    private void validateUsableAccount(AccountUser accountUser) {
        if (!"N".equals(accountUser.getDeletedYn())
                || !"Y".equals(accountUser.getActiveYn())) {
            throw new BusinessException(ErrorCode.ACCOUNT_INACTIVE);
        }

        if (!"N".equals(accountUser.getLockedYn())) {
            throw new BusinessException(ErrorCode.ACCOUNT_LOCKED);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        String forwardedFor = request.getHeader("X-Forwarded-For");

        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }

        return request.getRemoteAddr();
    }

    private String getUserAgent(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        String userAgent = request.getHeader("User-Agent");

        if (userAgent == null) {
            return null;
        }

        if (userAgent.length() > 255) {
            return userAgent.substring(0, 255);
        }

        return userAgent;
    }
}