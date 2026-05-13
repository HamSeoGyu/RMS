package com.robot4.rms.center.repository;

import com.robot4.rms.center.dto.CenterSearchRequest;
import com.robot4.rms.center.entity.Center;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CenterRepository extends JpaRepository<Center, Integer> {

    Optional<Center> findByCenterIdAndDeletedYn(Integer centerId, String deletedYn);

    @Query("SELECT c FROM Center c WHERE c.deletedYn = 'N' " +
            "AND (:#{#request.rentalCompanyId} IS NULL OR c.rentalCompanyId = :#{#request.rentalCompanyId}) " +
            "AND (:#{#request.centerName} IS NULL OR c.centerName LIKE %:#{#request.centerName}%) " +
            "AND (:#{#request.activeYn} IS NULL OR c.activeYn = :#{#request.activeYn})")
    Page<Center> findCentersByCondition(@Param("request") CenterSearchRequest request, Pageable pageable);

    @Query("SELECT c FROM Center c WHERE c.centerId = :centerId AND c.deletedYn = 'N' AND c.activeYn = 'Y'")
    Optional<Center> findActiveById(@Param("centerId") Integer centerId);
}