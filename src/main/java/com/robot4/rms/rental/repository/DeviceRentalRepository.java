package com.robot4.rms.rental.repository;

import com.robot4.rms.rental.entity.DeviceRental;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeviceRentalRepository extends JpaRepository<DeviceRental, Long> {

    /**
     * 디바이스 임대 현황 왼쪽 패널: 지점별 총수량 / 임대중 수량
     */
    @Query(value = """
            select
                c.center_id as centerId,
                c.center_name as centerName,
                count(d.device_id) as totalDeviceCount,
                sum(case when d.rental_availability_cd = 'RENTED' then 1 else 0 end) as rentedDeviceCount,
                sum(case when d.rental_availability_cd = 'AVAILABLE' then 1 else 0 end) as availableDeviceCount
            from center c
            left join device d
                   on d.center_id = c.center_id
                  and d.deleted_yn = 'N'
                  and d.active_yn = 'Y'
            where c.deleted_yn = 'N'
              and c.active_yn = 'Y'
              and (
                    :searchKeyword is null
                    or c.center_name like concat('%', :searchKeyword, '%')
                  )
            group by c.center_id, c.center_name
            order by c.center_name asc
            """, nativeQuery = true)
    List<RentalCenterCountRow> countByCenter(@Param("searchKeyword") String searchKeyword);

    /**
     * 디바이스 임대 현황 목록 조회
     */
    @Query(
            value = """
                select
                    dr.rental_id as rentalId,
                    dr.rental_status_cd as rentalStatusCd,
                    dr.approval_status_cd as approvalStatusCd,

                    c.center_id as centerId,
                    c.center_name as centerName,

                    u.user_id as userId,
                    u.user_name as userName,

                    dr.created_at as requestedAt,

                    dr.planned_start_at as plannedStartAt,
                    dr.return_due_at as returnDueAt,
                    dr.received_at as receivedAt,
                    dr.wearing_yn as wearingYn,

                    d.device_id as deviceId,
                    d.device_no as deviceNo,

                    m.model_id as modelId,
                    m.model_name as modelName,

                    mv.model_version_id as modelVersionId,
                    mv.model_version as modelVersion,

                    d.battery_level as batteryLevel,

                    dr.returned_at as returnedAt
                from device_rental dr
                join device d
                  on d.device_id = dr.device_id
                 and d.deleted_yn = 'N'
                 and d.active_yn = 'Y'
                join center c
                  on c.center_id = dr.center_id
                 and c.deleted_yn = 'N'
                 and c.active_yn = 'Y'
                join app_user u
                  on u.user_id = dr.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'
                join device_model_version mv
                  on mv.model_version_id = d.model_version_id
                 and mv.deleted_yn = 'N'
                 and mv.active_yn = 'Y'
                join device_model m
                  on m.model_id = mv.model_id
                 and m.deleted_yn = 'N'
                 and m.active_yn = 'Y'
                where dr.deleted_yn = 'N'
                  and dr.active_yn = 'Y'
                  and (:centerId is null or c.center_id = :centerId)
                  and (:rentalStatusCd is null or dr.rental_status_cd = :rentalStatusCd)
                  and (:approvalStatusCd is null or dr.approval_status_cd = :approvalStatusCd)
                  and (
                        :searchKeyword is null
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                        or u.user_name like concat('%', :searchKeyword, '%')
                        or cast(u.user_id as char) like concat('%', :searchKeyword, '%')
                      )
                order by dr.created_at desc, dr.rental_id desc
                """,
            countQuery = """
                select count(*)
                from device_rental dr
                join device d
                  on d.device_id = dr.device_id
                 and d.deleted_yn = 'N'
                 and d.active_yn = 'Y'
                join center c
                  on c.center_id = dr.center_id
                 and c.deleted_yn = 'N'
                 and c.active_yn = 'Y'
                join app_user u
                  on u.user_id = dr.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'
                join device_model_version mv
                  on mv.model_version_id = d.model_version_id
                 and mv.deleted_yn = 'N'
                 and mv.active_yn = 'Y'
                join device_model m
                  on m.model_id = mv.model_id
                 and m.deleted_yn = 'N'
                 and m.active_yn = 'Y'
                where dr.deleted_yn = 'N'
                  and dr.active_yn = 'Y'
                  and (:centerId is null or c.center_id = :centerId)
                  and (:rentalStatusCd is null or dr.rental_status_cd = :rentalStatusCd)
                  and (:approvalStatusCd is null or dr.approval_status_cd = :approvalStatusCd)
                  and (
                        :searchKeyword is null
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                        or u.user_name like concat('%', :searchKeyword, '%')
                        or cast(u.user_id as char) like concat('%', :searchKeyword, '%')
                      )
                """,
            nativeQuery = true
    )
    Page<RentalListRow> searchRentals(
            @Param("centerId") Integer centerId,
            @Param("rentalStatusCd") String rentalStatusCd,
            @Param("approvalStatusCd") String approvalStatusCd,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );

    /**
     * 신청자 클릭 시 임대 이력 Draw 조회
     */
    @Query(value = """
            select
                dr.rental_id as rentalId,
                dr.rental_status_cd as rentalStatusCd,
                dr.approval_status_cd as approvalStatusCd,
                c.center_id as centerId,
                c.center_name as centerName,
                u.user_id as userId,
                u.user_name as userName,
                dr.planned_start_at as plannedStartAt,
                dr.return_due_at as returnDueAt,
                dr.received_at as receivedAt,
                dr.wearing_yn as wearingYn,
                d.device_id as deviceId,
                d.device_no as deviceNo,
                m.model_id as modelId,
                m.model_name as modelName,
                d.battery_level as batteryLevel,
                dr.returned_at as returnedAt
            from device_rental dr
            join device d on d.device_id = dr.device_id
            join center c on c.center_id = dr.center_id
            join app_user u on u.user_id = dr.user_id
            join device_model_version mv on mv.model_version_id = d.model_version_id
            join device_model m on m.model_id = mv.model_id
            where dr.user_id = :userId
              and dr.deleted_yn = 'N'
              and dr.active_yn = 'Y'
              and d.deleted_yn = 'N'
              and d.active_yn = 'Y'
              and c.deleted_yn = 'N'
              and c.active_yn = 'Y'
              and u.deleted_yn = 'N'
              and u.active_yn = 'Y'
              and mv.deleted_yn = 'N'
              and mv.active_yn = 'Y'
              and m.deleted_yn = 'N'
              and m.active_yn = 'Y'
            order by dr.created_at desc, dr.rental_id desc
            """, nativeQuery = true)
    List<RentalHistoryRow> findUserRentalHistory(@Param("userId") Integer userId);
    @Query("""
        select r
        from DeviceRental r
        where r.rentalId = :rentalId
          and r.deletedYn = 'N'
          and r.activeYn = 'Y'
        """)
    Optional<DeviceRental> findActiveById(@Param("rentalId") Long rentalId);

    @Query("""
        select case when count(r) > 0 then true else false end
        from DeviceRental r
        where r.rentalId = :rentalId
          and r.deviceId = :deviceId
          and r.userId = :userId
          and r.deletedYn = 'N'
          and r.activeYn = 'Y'
        """)
    boolean existsActiveRentalMapping(
            @Param("rentalId") Long rentalId,
            @Param("deviceId") Integer deviceId,
            @Param("userId") Integer userId
    );

    @Query(value = """
        select
            dr.rental_id as rentalId,

            dr.rental_status_cd as rentalStatusCd,
            coalesce(rental_status_dtl.code_name, dr.rental_status_cd) as rentalStatusName,

            dr.approval_status_cd as approvalStatusCd,
            coalesce(approval_status_dtl.code_name, dr.approval_status_cd) as approvalStatusName,

            c.center_id as centerId,
            c.center_name as centerName,

            u.user_id as userId,
            u.user_name as userName,
            u.user_phone as userPhone,

            d.device_id as deviceId,
            d.device_no as deviceNo,

            m.model_id as modelId,
            m.model_name as modelName,

            mv.model_version_id as modelVersionId,
            mv.model_version as modelVersion,

            d.battery_level as batteryLevel,

            dr.created_at as requestedAt,
            dr.planned_start_at as plannedStartAt,
            dr.return_due_at as returnDueAt,
            dr.received_at as receivedAt,
            dr.returned_at as returnedAt,

            dr.wearing_yn as wearingYn,

            dr.request_manager_id as requestManagerId,
            dr.request_manager_name_snapshot as requestManagerNameSnapshot,

            dr.approval_manager_id as approvalManagerId,
            dr.approval_manager_name_snapshot as approvalManagerNameSnapshot,

            dr.remark as remark,

            dr.created_at as createdAt,
            dr.updated_at as updatedAt

        from device_rental dr

        join device d
          on d.device_id = dr.device_id
         and d.deleted_yn = 'N'
         and d.active_yn = 'Y'

        join center c
          on c.center_id = dr.center_id
         and c.deleted_yn = 'N'
         and c.active_yn = 'Y'

        join app_user u
          on u.user_id = dr.user_id
         and u.deleted_yn = 'N'
         and u.active_yn = 'Y'

        join device_model_version mv
          on mv.model_version_id = d.model_version_id
         and mv.deleted_yn = 'N'
         and mv.active_yn = 'Y'

        join device_model m
          on m.model_id = mv.model_id
         and m.deleted_yn = 'N'
         and m.active_yn = 'Y'

        left join tb_code rental_status_code
          on rental_status_code.code_group_cd = 'RENTAL_STATUS'
         and rental_status_code.deleted_yn = 'N'
         and rental_status_code.active_yn = 'Y'

        left join tb_code_dtl rental_status_dtl
          on rental_status_dtl.code_id = rental_status_code.code_id
         and rental_status_dtl.code_value_cd = dr.rental_status_cd
         and rental_status_dtl.deleted_yn = 'N'
         and rental_status_dtl.active_yn = 'Y'

        left join tb_code approval_status_code
          on approval_status_code.code_group_cd = 'APPROVAL_STATUS'
         and approval_status_code.deleted_yn = 'N'
         and approval_status_code.active_yn = 'Y'

        left join tb_code_dtl approval_status_dtl
          on approval_status_dtl.code_id = approval_status_code.code_id
         and approval_status_dtl.code_value_cd = dr.approval_status_cd
         and approval_status_dtl.deleted_yn = 'N'
         and approval_status_dtl.active_yn = 'Y'

        where dr.rental_id = :rentalId
          and dr.deleted_yn = 'N'
          and dr.active_yn = 'Y'
        """, nativeQuery = true)
    Optional<RentalDetailRow> findRentalDetailById(
            @Param("rentalId") Long rentalId
    );
    @Query("""
        select case when count(r) > 0 then true else false end
        from DeviceRental r
        where r.deviceId = :deviceId
          and r.deletedYn = 'N'
          and r.activeYn = 'Y'
          and (:excludeRentalId is null or r.rentalId <> :excludeRentalId)
          and r.rentalStatusCd not in ('RETURNED', 'CANCELLED')
        """)
    boolean existsActiveOngoingRentalByDeviceId(
            @Param("deviceId") Integer deviceId,
            @Param("excludeRentalId") Long excludeRentalId
    );
    @Query(
            value = """
                select
                    dr.rental_id as rentalId,

                    u.user_id as userId,
                    u.user_name as userName,
                    u.user_phone as userPhone,

                    d.device_id as deviceId,
                    d.device_no as deviceNo,

                    c.center_id as centerId,
                    c.center_name as centerName,

                    m.model_id as modelId,
                    m.model_name as modelName,

                    mv.model_version_id as modelVersionId,
                    mv.model_version as modelVersion,

                    dr.rental_status_cd as rentalStatusCd,
                    coalesce(rental_status_dtl.code_name, dr.rental_status_cd) as rentalStatusName,

                    dr.approval_status_cd as approvalStatusCd,
                    coalesce(approval_status_dtl.code_name, dr.approval_status_cd) as approvalStatusName,

                    dr.created_at as requestedAt,
                    dr.planned_start_at as plannedStartAt,
                    dr.return_due_at as returnDueAt,
                    dr.received_at as receivedAt,
                    dr.returned_at as returnedAt,

                    dr.wearing_yn as rentalWearingYn,

                    coalesce(bcs.battery_level, d.battery_level) as batteryLevel,
                    bcs.wearing_yn as currentWearingYn,

                    bcs.resp_rate as respRate,
                    bcs.heart_rate as heartRate,
                    bcs.step_count as stepCount,

                    bcs.latitude as latitude,
                    bcs.longitude as longitude,
                    bcs.location_address as locationAddress,
                    bcs.last_received_at as lastReceivedAt

                from device_rental dr

                join app_user u
                  on u.user_id = dr.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'

                join device d
                  on d.device_id = dr.device_id
                 and d.deleted_yn = 'N'
                 and d.active_yn = 'Y'

                join center c
                  on c.center_id = dr.center_id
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

                left join biometric_current_status bcs
                  on bcs.device_id = dr.device_id
                 and bcs.user_id = dr.user_id
                 and bcs.rental_id = dr.rental_id
                 and bcs.deleted_yn = 'N'
                 and bcs.active_yn = 'Y'

                left join tb_code rental_status_code
                  on rental_status_code.code_group_cd = 'RENTAL_STATUS'
                 and rental_status_code.deleted_yn = 'N'
                 and rental_status_code.active_yn = 'Y'

                left join tb_code_dtl rental_status_dtl
                  on rental_status_dtl.code_id = rental_status_code.code_id
                 and rental_status_dtl.code_value_cd = dr.rental_status_cd
                 and rental_status_dtl.deleted_yn = 'N'
                 and rental_status_dtl.active_yn = 'Y'

                left join tb_code approval_status_code
                  on approval_status_code.code_group_cd = 'APPROVAL_STATUS'
                 and approval_status_code.deleted_yn = 'N'
                 and approval_status_code.active_yn = 'Y'

                left join tb_code_dtl approval_status_dtl
                  on approval_status_dtl.code_id = approval_status_code.code_id
                 and approval_status_dtl.code_value_cd = dr.approval_status_cd
                 and approval_status_dtl.deleted_yn = 'N'
                 and approval_status_dtl.active_yn = 'Y'

                where dr.user_id = :userId
                  and dr.deleted_yn = 'N'
                  and dr.active_yn = 'Y'
                  and dr.rental_status_cd not in ('RETURNED', 'CANCELLED')
                  and (
                        :searchKeyword is null
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                      )
                order by dr.created_at desc, dr.rental_id desc
                """,
            countQuery = """
                select count(*)
                from device_rental dr

                join app_user u
                  on u.user_id = dr.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'

                join device d
                  on d.device_id = dr.device_id
                 and d.deleted_yn = 'N'
                 and d.active_yn = 'Y'

                join center c
                  on c.center_id = dr.center_id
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

                where dr.user_id = :userId
                  and dr.deleted_yn = 'N'
                  and dr.active_yn = 'Y'
                  and dr.rental_status_cd not in ('RETURNED', 'CANCELLED')
                  and (
                        :searchKeyword is null
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                      )
                """,
            nativeQuery = true
    )
    Page<UserRentalStatusRow> findUserRentalStatuses(
            @Param("userId") Integer userId,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );
    @Query(value = """
        select
            dr.rental_id as rentalId,
            d.device_id as deviceId,
            d.device_no as deviceNo,
            dr.user_id as userId
        from device_rental dr
        join device d
          on d.device_id = dr.device_id
         and d.deleted_yn = 'N'
         and d.active_yn = 'Y'
        where d.device_no = :deviceNo
          and dr.deleted_yn = 'N'
          and dr.active_yn = 'Y'
          and dr.rental_status_cd not in ('RETURNED', 'CANCELLED')
        order by
            case dr.rental_status_cd
                when 'IN_USE' then 1
                when 'RECEIVED' then 2
                when 'RENTAL_APPROVED' then 3
                when 'REQUESTED' then 4
                else 9
            end,
            dr.rental_id desc
        limit 1
        """, nativeQuery = true)
    Optional<DrValueCurrentRentalRow> findCurrentRentalByDeviceNoForDrValue(
            @Param("deviceNo") String deviceNo
    );
}