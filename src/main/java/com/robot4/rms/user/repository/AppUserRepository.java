package com.robot4.rms.user.repository;

import com.robot4.rms.user.dto.UserListResponse;
import com.robot4.rms.user.entity.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    @Query("""
            select u
            from AppUser u
            where u.userId = :userId
              and u.deletedYn = 'N'
            """)
    Optional<AppUser> findByUserIdAndDeletedYnN(@Param("userId") Integer userId);

    @Query("""
            select new com.robot4.rms.user.dto.UserListResponse(
                u.userId,
                u.userName,
                u.userPhone,
                u.birthDate,
                u.gender,
                u.activeYn,
                u.joinedAt,
                u.createdAt,
                u.updatedAt
            )
            from AppUser u
            where u.deletedYn = 'N'
              and (:activeYn is null or u.activeYn = :activeYn)
              and (
                    :searchKeyword is null
                    or u.userName like concat('%', :searchKeyword, '%')
                    or u.userPhone like concat('%', :searchKeyword, '%')
                    or u.gender like concat('%', :searchKeyword, '%')
                  )
            order by u.userId desc
            """)
    Page<UserListResponse> searchUsers(
            @Param("activeYn") String activeYn,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );
}