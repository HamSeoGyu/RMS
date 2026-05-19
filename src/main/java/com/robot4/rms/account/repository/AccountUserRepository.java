package com.robot4.rms.account.repository;

import com.robot4.rms.account.entity.AccountUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountUserRepository extends JpaRepository<AccountUser, Long> {

    Optional<AccountUser> findByLoginIdAndDeletedYnAndActiveYn(
            String loginId,
            String deletedYn,
            String activeYn
    );
}