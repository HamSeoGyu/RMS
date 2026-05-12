package com.robot4.rms.device.repository;

import com.robot4.rms.device.dto.DeviceCenterCountResponse;
import com.robot4.rms.device.dto.DeviceListResponse;
import com.robot4.rms.device.entity.Device;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Integer> {

    @Query("""
            select new com.robot4.rms.device.dto.DeviceCenterCountResponse(
                c.centerId,
                c.centerName,
                count(d.deviceId)
            )
            from Device d
            join d.center c
            join d.modelVersion mv
            join mv.model m
            where d.deletedYn = 'N'
              and d.activeYn = 'Y'
              and c.deletedYn = 'N'
              and c.activeYn = 'Y'
              and mv.deletedYn = 'N'
              and mv.activeYn = 'Y'
              and m.deletedYn = 'N'
              and m.activeYn = 'Y'
              and (
                    :searchKeyword is null
                    or c.centerName like concat('%', :searchKeyword, '%')
                    or d.deviceNo like concat('%', :searchKeyword, '%')
                    or m.modelName like concat('%', :searchKeyword, '%')
                  )
            group by c.centerId, c.centerName
            order by c.centerName asc
            """)
    List<DeviceCenterCountResponse> countByCenter(
            @Param("searchKeyword") String searchKeyword
    );

    @Query("""
            select count(d.deviceId)
            from Device d
            join d.center c
            join d.modelVersion mv
            join mv.model m
            where d.deletedYn = 'N'
              and d.activeYn = 'Y'
              and d.shipmentStatusCd = 'UNSHIPPED'
              and c.deletedYn = 'N'
              and c.activeYn = 'Y'
              and mv.deletedYn = 'N'
              and mv.activeYn = 'Y'
              and m.deletedYn = 'N'
              and m.activeYn = 'Y'
              and (
                    :searchKeyword is null
                    or c.centerName like concat('%', :searchKeyword, '%')
                    or d.deviceNo like concat('%', :searchKeyword, '%')
                    or m.modelName like concat('%', :searchKeyword, '%')
                  )
            """)
    long countUnshippedDevices(
            @Param("searchKeyword") String searchKeyword
    );

    @Query("""
            select new com.robot4.rms.device.dto.DeviceListResponse(
                d.deviceId,
                d.deviceNo,

                c.centerId,
                c.centerName,

                m.modelId,
                m.modelName,

                d.deviceStatusCd,
                d.rentalAvailabilityCd,

                d.batteryLevel,

                d.lastRentedAt,
                d.lastAsAt,
                d.warehousedAt,

                d.remark,

                d.sentToCenterAt,
                d.shipmentStatusCd,
                d.shipmentStatusCd,

                d.replacedAt,
                d.replacementReason,
                d.statusUpdatedAt
            )
            from Device d
            join d.center c
            join d.modelVersion mv
            join mv.model m
            where d.deletedYn = 'N'
              and d.activeYn = 'Y'
              and c.deletedYn = 'N'
              and c.activeYn = 'Y'
              and mv.deletedYn = 'N'
              and mv.activeYn = 'Y'
              and m.deletedYn = 'N'
              and m.activeYn = 'Y'
              and (:centerId is null or c.centerId = :centerId)
              and (:modelId is null or m.modelId = :modelId)
              and (:deviceStatusCd is null or d.deviceStatusCd = :deviceStatusCd)
              and (:rentalAvailabilityCd is null or d.rentalAvailabilityCd = :rentalAvailabilityCd)
              and (
                    :searchKeyword is null
                    or c.centerName like concat('%', :searchKeyword, '%')
                    or d.deviceNo like concat('%', :searchKeyword, '%')
                    or m.modelName like concat('%', :searchKeyword, '%')
                  )
            order by d.deviceId desc
            """)
    Page<DeviceListResponse> searchDevices(
            @Param("centerId") Integer centerId,
            @Param("modelId") Integer modelId,
            @Param("deviceStatusCd") String deviceStatusCd,
            @Param("rentalAvailabilityCd") String rentalAvailabilityCd,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );

    @Query("""
            select count(d.deviceId)
            from Device d
            join d.modelVersion mv
            join mv.model m
            where m.modelId = :modelId
              and d.deletedYn = 'N'
              and d.activeYn = 'Y'
              and mv.deletedYn = 'N'
              and mv.activeYn = 'Y'
              and m.deletedYn = 'N'
              and m.activeYn = 'Y'
            """)
    long countActiveDevicesByModelId(@Param("modelId") Integer modelId);

    @Query("""
            select d
            from Device d
            where d.deviceId = :deviceId
              and d.deletedYn = 'N'
              and d.activeYn = 'Y'
            """)
    Optional<Device> findActiveById(@Param("deviceId") Integer deviceId);

    @Query("""
            select case when count(d) > 0 then true else false end
            from Device d
            where d.deviceNo = :deviceNo
              and d.deletedYn = 'N'
              and (:excludeDeviceId is null or d.deviceId <> :excludeDeviceId)
            """)
    boolean existsActiveDeviceNo(
            @Param("deviceNo") String deviceNo,
            @Param("excludeDeviceId") Integer excludeDeviceId
    );

    @Query(value = """
            select
                count(d.device_id) as totalCount,

                sum(case
                    when d.shipment_status_cd = 'UNSHIPPED'
                    then 1 else 0
                end) as unshippedCount,

                sum(case
                    when d.shipment_status_cd = 'SHIPPED'
                    then 1 else 0
                end) as shippedCount,

                sum(case
                    when d.replaced_at is not null
                    then 1 else 0
                end) as replacedCount,

                sum(case
                    when d.disposed_at is not null
                      or d.device_status_cd = 'DISPOSED'
                    then 1 else 0
                end) as disposedCount,

                sum(case
                    when d.device_status_cd = 'RENTED'
                      or d.rental_availability_cd = 'RENTED'
                    then 1 else 0
                end) as rentedCount,

                sum(case
                    when d.device_status_cd = 'RENTAL_WAITING'
                    then 1 else 0
                end) as rentalWaitingCount,

                sum(case
                    when d.device_status_cd = 'AS_RECEIVED'
                    then 1 else 0
                end) as asReceivedCount,

                sum(case
                    when d.device_status_cd = 'AS_IN_PROGRESS'
                    then 1 else 0
                end) as asInProgressCount,

                sum(case
                    when d.shipment_status_cd = 'RETURNED_TO_CENTER'
                      or d.device_status_cd in ('RETURNED', 'RETURN')
                    then 1 else 0
                end) as returnedCount

            from device d
            join center c
              on c.center_id = d.center_id
             and c.deleted_yn = 'N'
             and c.active_yn = 'Y'
            join device_model_version mv
              on mv.model_version_id = d.model_version_id
             and mv.deleted_yn = 'N'
             and mv.active_yn = 'Y'
            join device_model m
              on m.model_id = mv.model_id
             and m.deleted_yn = 'N'
             and m.active_yn = 'Y'
            where d.deleted_yn = 'N'
              and d.active_yn = 'Y'
              and (:centerId is null or c.center_id = :centerId)
              and (:modelId is null or m.model_id = :modelId)
              and (:deviceStatusCd is null or d.device_status_cd = :deviceStatusCd)
              and (:rentalAvailabilityCd is null or d.rental_availability_cd = :rentalAvailabilityCd)
              and (
                    :searchKeyword is null
                    or c.center_name like concat('%', :searchKeyword, '%')
                    or d.device_no like concat('%', :searchKeyword, '%')
                    or m.model_name like concat('%', :searchKeyword, '%')
                  )
            """, nativeQuery = true)
    DeviceCountRow countDevices(
            @Param("centerId") Integer centerId,
            @Param("modelId") Integer modelId,
            @Param("deviceStatusCd") String deviceStatusCd,
            @Param("rentalAvailabilityCd") String rentalAvailabilityCd,
            @Param("searchKeyword") String searchKeyword
    );

    @Query(value = """
            select
                d.device_status_cd as deviceStatusCd,
                coalesce(cd.code_name, d.device_status_cd) as deviceStatusName,
                count(d.device_id) as deviceCount
            from device d
            join center c
              on c.center_id = d.center_id
             and c.deleted_yn = 'N'
             and c.active_yn = 'Y'
            join device_model_version mv
              on mv.model_version_id = d.model_version_id
             and mv.deleted_yn = 'N'
             and mv.active_yn = 'Y'
            join device_model m
              on m.model_id = mv.model_id
             and m.deleted_yn = 'N'
             and m.active_yn = 'Y'
            left join tb_code cg
              on cg.code_group_cd = 'DEVICE_STATUS'
             and cg.deleted_yn = 'N'
             and cg.active_yn = 'Y'
            left join tb_code_dtl cd
              on cd.code_id = cg.code_id
             and cd.code_value_cd = d.device_status_cd
             and cd.deleted_yn = 'N'
             and cd.active_yn = 'Y'
            where d.deleted_yn = 'N'
              and d.active_yn = 'Y'
              and (:centerId is null or c.center_id = :centerId)
              and (:modelId is null or m.model_id = :modelId)
              and (:rentalAvailabilityCd is null or d.rental_availability_cd = :rentalAvailabilityCd)
              and (
                    :searchKeyword is null
                    or c.center_name like concat('%', :searchKeyword, '%')
                    or d.device_no like concat('%', :searchKeyword, '%')
                    or m.model_name like concat('%', :searchKeyword, '%')
                  )
            group by d.device_status_cd, cd.code_name
            order by deviceCount desc, d.device_status_cd asc
            """, nativeQuery = true)
    List<DeviceStatusCountRow> countDevicesByStatus(
            @Param("centerId") Integer centerId,
            @Param("modelId") Integer modelId,
            @Param("rentalAvailabilityCd") String rentalAvailabilityCd,
            @Param("searchKeyword") String searchKeyword
    );
    @Query(value = """
        select
            d.device_id as deviceId,
            d.device_no as deviceNo,

            c.center_id as centerId,
            c.center_name as centerName,

            m.model_id as modelId,
            m.model_name as modelName,

            mv.model_version_id as modelVersionId,
            mv.model_version as modelVersion,

            d.device_status_cd as deviceStatusCd,
            coalesce(device_status_dtl.code_name, d.device_status_cd) as deviceStatusName,

            d.rental_availability_cd as rentalAvailabilityCd,
            coalesce(rental_availability_dtl.code_name, d.rental_availability_cd) as rentalAvailabilityName,

            d.shipment_status_cd as shipmentStatusCd,
            coalesce(shipment_status_dtl.code_name, d.shipment_status_cd) as shipmentStatusName,

            d.battery_level as batteryLevel,

            d.warehoused_at as warehousedAt,
            d.sent_to_center_at as sentToCenterAt,
            d.last_rented_at as lastRentedAt,
            d.last_as_at as lastAsAt,

            d.replaced_at as replacedAt,
            d.replacement_reason as replacementReason,

            d.disposed_at as disposedAt,
            d.disposal_reason_cd as disposalReasonCd,
            d.disposal_reason_detail as disposalReasonDetail,

            d.status_updated_at as statusUpdatedAt,

            d.remark as remark,

            d.created_at as createdAt,
            d.updated_at as updatedAt

        from device d
        join center c
          on c.center_id = d.center_id
         and c.deleted_yn = 'N'
         and c.active_yn = 'Y'

        join device_model_version mv
          on mv.model_version_id = d.model_version_id
         and mv.deleted_yn = 'N'
         and mv.active_yn = 'Y'

        join device_model m
          on m.model_id = mv.model_id
         and m.deleted_yn = 'N'
         and m.active_yn = 'Y'

        left join tb_code device_status_code
          on device_status_code.code_group_cd = 'DEVICE_STATUS'
         and device_status_code.deleted_yn = 'N'
         and device_status_code.active_yn = 'Y'

        left join tb_code_dtl device_status_dtl
          on device_status_dtl.code_id = device_status_code.code_id
         and device_status_dtl.code_value_cd = d.device_status_cd
         and device_status_dtl.deleted_yn = 'N'
         and device_status_dtl.active_yn = 'Y'

        left join tb_code rental_availability_code
          on rental_availability_code.code_group_cd = 'RENTAL_AVAILABILITY'
         and rental_availability_code.deleted_yn = 'N'
         and rental_availability_code.active_yn = 'Y'

        left join tb_code_dtl rental_availability_dtl
          on rental_availability_dtl.code_id = rental_availability_code.code_id
         and rental_availability_dtl.code_value_cd = d.rental_availability_cd
         and rental_availability_dtl.deleted_yn = 'N'
         and rental_availability_dtl.active_yn = 'Y'

        left join tb_code shipment_status_code
          on shipment_status_code.code_group_cd = 'DEVICE_SHIPMENT_STATUS'
         and shipment_status_code.deleted_yn = 'N'
         and shipment_status_code.active_yn = 'Y'

        left join tb_code_dtl shipment_status_dtl
          on shipment_status_dtl.code_id = shipment_status_code.code_id
         and shipment_status_dtl.code_value_cd = d.shipment_status_cd
         and shipment_status_dtl.deleted_yn = 'N'
         and shipment_status_dtl.active_yn = 'Y'

        where d.device_id = :deviceId
          and d.deleted_yn = 'N'
          and d.active_yn = 'Y'
        """, nativeQuery = true)
    Optional<DeviceDetailRow> findDeviceDetailById(
            @Param("deviceId") Integer deviceId
    );
}