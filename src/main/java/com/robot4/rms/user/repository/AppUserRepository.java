package com.robot4.rms.user.repository;

import com.robot4.rms.user.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Integer> {

    @Query("""
            select u
            from AppUser u
            where u.userId = :userId
              and u.deletedYn = 'N'
              and u.activeYn = 'Y'
            """)
    Optional<AppUser> findActiveById(@Param("userId") Integer userId);
}