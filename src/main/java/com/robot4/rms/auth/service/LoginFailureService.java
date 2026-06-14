package com.robot4.rms.auth.service;

import com.robot4.rms.account.entity.AccountUser;
import com.robot4.rms.account.repository.AccountUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 로그인 실패 카운트를 별도 트랜잭션(REQUIRES_NEW)으로 저장.
 *
 * login() 메서드가 BusinessException으로 롤백되더라도
 * 이 서비스의 트랜잭션은 독립적으로 커밋되어 카운트가 DB에 반영됨.
 */
@Service
@RequiredArgsConstructor
public class LoginFailureService {

    private final AccountUserRepository accountUserRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(Long accountId) {
        accountUserRepository.incrementFailedLoginCount(
                accountId,
                AccountUser.MAX_FAILED_LOGIN_COUNT
        );
    }
}