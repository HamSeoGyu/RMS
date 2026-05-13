package com.robot4.rms.rentalcompany.repository;

import com.robot4.rms.rentalcompany.dto.RentalCompanySearchRequest;
import com.robot4.rms.rentalcompany.entity.RentalCompany;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RentalCompanyRepository extends JpaRepository<RentalCompany, Integer> {

    Optional<RentalCompany> findByRentalCompanyIdAndDeletedYn(Integer id, String deletedYn);

    @Query("SELECT r FROM RentalCompany r WHERE r.deletedYn = 'N' " +
            "AND (:#{#request.managementCompanyId} IS NULL OR r.managementCompanyId = :#{#request.managementCompanyId}) " +
            "AND (:#{#request.activeYn} IS NULL OR r.activeYn = :#{#request.activeYn}) " +
            "AND (:#{#request.searchKeyword} IS NULL OR r.companyName LIKE %:#{#request.searchKeyword}%) " +
            "ORDER BY r.createdAt DESC")
    Page<RentalCompany> search(@Param("request") RentalCompanySearchRequest request, Pageable pageable);
}