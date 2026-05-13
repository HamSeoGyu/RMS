package com.robot4.rms.centermanager.repository;

import com.robot4.rms.centermanager.dto.CenterManagerSearchRequest;
import com.robot4.rms.centermanager.entity.CenterManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CenterManagerRepository extends JpaRepository<CenterManager, Integer> {

    Optional<CenterManager> findByManagerIdAndDeletedYn(Integer managerId, String deletedYn);

    @Query("SELECT m FROM CenterManager m WHERE m.deletedYn = 'N' " +
            "AND (:#{#request.centerId} IS NULL OR m.centerId = :#{#request.centerId}) " +
            "AND (:#{#request.activeYn} IS NULL OR m.activeYn = :#{#request.activeYn}) " +
            "AND (:#{#request.searchKeyword} IS NULL OR m.managerName LIKE %:#{#request.searchKeyword}%) " +
            "ORDER BY m.sortOrder ASC, m.createdAt DESC")
    Page<CenterManager> findManagersByCondition(@Param("request") CenterManagerSearchRequest request, Pageable pageable);
}