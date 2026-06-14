package com.robot4.rms.account.repository;

import com.robot4.rms.account.entity.AccountUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccountUserRepository extends JpaRepository<AccountUser, Long> {

    Optional<AccountUser> findByLoginIdAndDeletedYnAndActiveYn(
            String loginId,
            String deletedYn,
            String activeYn
    );

    /**
     * 로그인 실패 시 failed_login_count 증가 + MAX 도달 시 locked_yn = 'Y' 처리.
     * 별도 트랜잭션(REQUIRES_NEW)에서 호출해 롤백 영향을 받지 않도록 함.
     */
    @Modifying
    @Query(value = """
            UPDATE account_user
            SET
                failed_login_count = failed_login_count + 1,
                locked_yn = CASE
                    WHEN failed_login_count + 1 >= :maxCount THEN 'Y'
                    ELSE locked_yn
                END,
                updated_at = NOW()
            WHERE account_id = :accountId
            """, nativeQuery = true)
    void incrementFailedLoginCount(
            @Param("accountId") Long accountId,
            @Param("maxCount") int maxCount
    );
}