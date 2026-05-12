package com.robot4.rms.device.repository;

import com.robot4.rms.device.dto.DeviceModelVersionItemResponse;
import com.robot4.rms.device.entity.DeviceModelVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeviceModelVersionRepository extends JpaRepository<DeviceModelVersion, Integer> {

    @Query("""
            select new com.robot4.rms.device.dto.DeviceModelVersionItemResponse(
                v.modelVersionId,
                v.modelVersion,
                v.modelCode,
                v.manualFileId,
                v.releasedAt,
                v.specification,
                v.remark
            )
            from DeviceModelVersion v
            join v.model m
            where m.modelId = :modelId
              and m.deletedYn = 'N'
              and m.activeYn = 'Y'
              and v.deletedYn = 'N'
              and v.activeYn = 'Y'
            order by v.releasedAt desc, v.modelVersionId desc
            """)
    List<DeviceModelVersionItemResponse> findVersionsByModelId(@Param("modelId") Integer modelId);

    @Query("""
            select v
            from DeviceModelVersion v
            join fetch v.model m
            where v.modelVersionId = :modelVersionId
              and v.deletedYn = 'N'
              and v.activeYn = 'Y'
              and m.deletedYn = 'N'
              and m.activeYn = 'Y'
            """)
    Optional<DeviceModelVersion> findActiveById(@Param("modelVersionId") Integer modelVersionId);
}