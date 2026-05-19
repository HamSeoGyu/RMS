package com.robot4.rms.auth.service;

import com.robot4.rms.account.entity.AccountUser;
import com.robot4.rms.account.repository.AccountUserRepository;
import com.robot4.rms.auth.dto.LoginRequest;
import com.robot4.rms.auth.dto.LoginResponse;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import com.robot4.rms.global.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.robot4.rms.global.util.TextUtils.requireText;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final AccountUserRepository accountUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String loginId = requireText(request.loginId(), "로그인 아이디는 필수입니다.");
        String password = requireText(request.password(), "비밀번호는 필수입니다.");

        AccountUser accountUser = accountUserRepository
                .findByLoginIdAndDeletedYnAndActiveYn(loginId, "N", "Y")
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_LOGIN));

        if (!"N".equals(accountUser.getLockedYn())) {
            throw new BusinessException(ErrorCode.ACCOUNT_LOCKED);
        }

        if (!passwordEncoder.matches(password, accountUser.getPasswordHash())) {
            throw new BusinessException(ErrorCode.INVALID_LOGIN);
        }

        accountUser.updateLastLoginAt();

        String accessToken = jwtTokenProvider.createAccessToken(accountUser);

        return new LoginResponse(
                accessToken,
                "Bearer",
                accountUser.getAccountId(),
                accountUser.getLoginId(),
                accountUser.getAccountName(),
                accountUser.getOrganizationTypeCd(),
                accountUser.getOrganizationId(),
                accountUser.getRoleCd()
        );
    }
}