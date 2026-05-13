package com.robot4.rms.managementcompanymanager.repository;

import com.robot4.rms.managementcompanymanager.dto.ManagementCompanyManagerSearchRequest;
import com.robot4.rms.managementcompanymanager.entity.ManagementCompanyManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ManagementCompanyManagerRepository extends JpaRepository<ManagementCompanyManager, Integer> {

    Optional<ManagementCompanyManager> findByManagerIdAndDeletedYn(Integer id, String deletedYn);

    @Query("SELECT m FROM ManagementCompanyManager m WHERE m.deletedYn = 'N' " +
            "AND (:#{#request.managementCompanyId} IS NULL OR m.managementCompanyId = :#{#request.managementCompanyId}) " +
            "AND (:#{#request.activeYn} IS NULL OR m.activeYn = :#{#request.activeYn}) " +
            "AND (:#{#request.searchKeyword} IS NULL OR m.managerName LIKE %:#{#request.searchKeyword}%) " +
            "ORDER BY m.sortOrder ASC, m.createdAt DESC")
    Page<ManagementCompanyManager> search(@Param("request") ManagementCompanyManagerSearchRequest request, Pageable pageable);
}