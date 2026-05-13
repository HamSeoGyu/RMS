package com.robot4.rms.device.repository;

import com.robot4.rms.device.dto.DeviceModelVersionItemResponse;
import com.robot4.rms.device.entity.DeviceModelVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.robot4.rms.device.dto.DeviceModelVersionListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    @Query("""
        select new com.robot4.rms.device.dto.DeviceModelVersionListResponse(
            v.modelVersionId,
            m.modelId,
            m.modelName,
            v.manualFileId,
            v.modelVersion,
            v.modelCode,
            v.specification,
            v.releasedAt,
            v.activeYn,
            v.remark,
            v.createdAt,
            v.updatedAt
        )
        from DeviceModelVersion v
        join v.model m
        where v.deletedYn = 'N'
          and m.deletedYn = 'N'
          and (:modelId is null or m.modelId = :modelId)
          and (:searchKeyword is null
               or m.modelName like concat('%', :searchKeyword, '%')
               or v.modelVersion like concat('%', :searchKeyword, '%')
               or v.modelCode like concat('%', :searchKeyword, '%'))
        order by v.modelVersionId desc
        """)
    Page<DeviceModelVersionListResponse> searchModelVersions(
            @Param("modelId") Integer modelId,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );

    @Query("""
        select new com.robot4.rms.device.dto.DeviceModelVersionListResponse(
            v.modelVersionId,
            m.modelId,
            m.modelName,
            v.manualFileId,
            v.modelVersion,
            v.modelCode,
            v.specification,
            v.releasedAt,
            v.activeYn,
            v.remark,
            v.createdAt,
            v.updatedAt
        )
        from DeviceModelVersion v
        join v.model m
        where v.modelVersionId = :modelVersionId
          and v.deletedYn = 'N'
          and m.deletedYn = 'N'
        """)
    Optional<DeviceModelVersionListResponse> findVersionDetailResponse(
            @Param("modelVersionId") Integer modelVersionId
    );

    @Query("""
        select v
        from DeviceModelVersion v
        join fetch v.model m
        where v.modelVersionId = :modelVersionId
          and v.deletedYn = 'N'
          and m.deletedYn = 'N'
        """)
    Optional<DeviceModelVersion> findActiveVersionById(
            @Param("modelVersionId") Integer modelVersionId
    );

    @Query(value = """
        select count(*)
        from device_model_version
        where model_id = :modelId
          and model_version = :modelVersion
          and deleted_yn = 'N'
          and (:excludeModelVersionId is null or model_version_id <> :excludeModelVersionId)
        """, nativeQuery = true)
    long countActiveModelVersion(
            @Param("modelId") Integer modelId,
            @Param("modelVersion") String modelVersion,
            @Param("excludeModelVersionId") Integer excludeModelVersionId
    );

    @Query(value = """
        select count(*)
        from device
        where model_version_id = :modelVersionId
          and deleted_yn = 'N'
          and active_yn = 'Y'
        """, nativeQuery = true)
    long countActiveDevicesByModelVersionId(
            @Param("modelVersionId") Integer modelVersionId
    );
}