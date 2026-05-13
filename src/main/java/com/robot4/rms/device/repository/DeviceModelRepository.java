package com.robot4.rms.device.repository;

import com.robot4.rms.device.dto.DeviceModelInfoResponse;
import com.robot4.rms.device.entity.DeviceModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.robot4.rms.device.dto.DeviceModelListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    @Query("""
        select new com.robot4.rms.device.dto.DeviceModelListResponse(
            m.modelId,
            m.modelName,
            m.manufacturerName,
            m.deviceTypeCd,
            m.activeYn,
            m.remark,
            m.createdAt,
            m.updatedAt
        )
        from DeviceModel m
        where m.deletedYn = 'N'
          and (:searchKeyword is null
               or m.modelName like concat('%', :searchKeyword, '%')
               or m.manufacturerName like concat('%', :searchKeyword, '%')
               or m.deviceTypeCd like concat('%', :searchKeyword, '%'))
        order by m.modelId desc
        """)
    Page<DeviceModelListResponse> searchModels(
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );

    @Query("""
        select m
        from DeviceModel m
        where m.modelId = :modelId
          and m.deletedYn = 'N'
        """)
    Optional<DeviceModel> findActiveModelById(@Param("modelId") Integer modelId);

    @Query(value = """
        select count(*)
        from device_model
        where model_name = :modelName
          and deleted_yn = 'N'
          and (:excludeModelId is null or model_id <> :excludeModelId)
        """, nativeQuery = true)
    long countActiveModelName(
            @Param("modelName") String modelName,
            @Param("excludeModelId") Integer excludeModelId
    );

    @Query(value = """
        select count(*)
        from device_model_version
        where model_id = :modelId
          and deleted_yn = 'N'
          and active_yn = 'Y'
        """, nativeQuery = true)
    long countActiveVersionsByModelId(@Param("modelId") Integer modelId);
}