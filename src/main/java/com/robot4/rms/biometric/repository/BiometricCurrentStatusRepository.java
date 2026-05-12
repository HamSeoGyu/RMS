package com.robot4.rms.biometric.repository;

import com.robot4.rms.biometric.entity.BiometricCurrentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BiometricCurrentStatusRepository extends JpaRepository<BiometricCurrentStatus, Integer> {

    @Query("""
            select b
            from BiometricCurrentStatus b
            where b.deviceId = :deviceId
            """)
    Optional<BiometricCurrentStatus> findByDeviceIdForReceive(
            @Param("deviceId") Integer deviceId
    );
}