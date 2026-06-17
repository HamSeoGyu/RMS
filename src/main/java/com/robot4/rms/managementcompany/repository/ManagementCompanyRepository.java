package com.robot4.rms.managementcompany.repository;

import com.robot4.rms.managementcompany.dto.ManagementCompanySearchRequest;
import com.robot4.rms.managementcompany.entity.ManagementCompany;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ManagementCompanyRepository extends JpaRepository<ManagementCompany, Integer> {

    Optional<ManagementCompany> findByManagementCompanyIdAndDeletedYn(Integer id, String deletedYn);

    @Query("SELECT m FROM ManagementCompany m WHERE m.deletedYn = 'N' " +
            "AND (:#{#request.activeYn} IS NULL OR m.activeYn = :#{#request.activeYn}) " +
            "AND (:#{#request.searchKeyword} IS NULL OR m.companyName LIKE %:#{#request.searchKeyword}%) " +
            "ORDER BY m.createdAt DESC")
    Page<ManagementCompany> search(@Param("request") ManagementCompanySearchRequest request, Pageable pageable);
}