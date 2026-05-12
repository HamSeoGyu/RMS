package com.robot4.rms.center.repository;

import com.robot4.rms.center.entity.Center;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CenterRepository extends JpaRepository<Center, Integer> {

    @Query("""
            select c
            from Center c
            where c.centerId = :centerId
              and c.deletedYn = 'N'
              and c.activeYn = 'Y'
            """)
    Optional<Center> findActiveById(@Param("centerId") Integer centerId);
}