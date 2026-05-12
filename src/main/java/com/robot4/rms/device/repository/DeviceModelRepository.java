package com.robot4.rms.device.repository;

import com.robot4.rms.device.dto.DeviceModelInfoResponse;
import com.robot4.rms.device.entity.DeviceModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DeviceModelRepository extends JpaRepository<DeviceModel, Integer> {

    @Query("""
            select new com.robot4.rms.device.dto.DeviceModelInfoResponse(
                m.modelId,
                m.modelName,
                m.manufacturerName,
                m.deviceTypeCd
            )
            from DeviceModel m
            where m.modelId = :modelId
              and m.deletedYn = 'N'
              and m.activeYn = 'Y'
            """)
    Optional<DeviceModelInfoResponse> findModelInfo(@Param("modelId") Integer modelId);
}