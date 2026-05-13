package com.robot4.rms.emergency.repository;

import com.robot4.rms.emergency.entity.EmergencyLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.time.LocalDateTime;

public interface EmergencyLogRepository extends JpaRepository<EmergencyLog, Long> {

    @Query(
            value = """
                    select
                        el.emergency_log_id as emergencyLogId,
                        d.device_id as deviceId,
                        d.device_no as deviceNo,
                        el.rental_id as rentalId,
                        c.center_id as centerId,
                        c.center_name as centerName,
                        m.model_id as modelId,
                        m.model_name as modelName,
                        u.user_id as userId,
                        u.user_name as userName,
                        el.emergency_type_cd as emergencyTypeCd,
                        el.severity_cd as severityCd,
                        el.action_status_cd as actionStatusCd,
                        el.resp_rate_at_event as respRateAtEvent,
                        el.action_content as actionContent,
                        el.occurred_at as occurredAt,
                        bcs.location_address as recentLocationAddress,
                        bcs.latitude as recentLatitude,
                        bcs.longitude as recentLongitude,
                        bcs.last_received_at as locationUpdatedAt,
                        el.remark as remark
                    from emergency_log el
                    join device d
                      on d.device_id = el.device_id
                     and d.deleted_yn = 'N'
                     and d.active_yn = 'Y'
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
                    join app_user u
                      on u.user_id = el.user_id
                     and u.deleted_yn = 'N'
                     and u.active_yn = 'Y'
                    left join biometric_current_status bcs
                      on bcs.device_id = el.device_id
                     and bcs.user_id = el.user_id
                     and bcs.deleted_yn = 'N'
                     and bcs.active_yn = 'Y'
                    where el.deleted_yn = 'N'
                      and el.active_yn = 'Y'
                      and (:centerId is null or c.center_id = :centerId)
                      and (:modelId is null or m.model_id = :modelId)
                      and (:userId is null or u.user_id = :userId)
                      and (:emergencyTypeCd is null or el.emergency_type_cd = :emergencyTypeCd)
                      and (:severityCd is null or el.severity_cd = :severityCd)
                      and (:actionStatusCd is null or el.action_status_cd = :actionStatusCd)
                      and (:fromAt is null or el.occurred_at >= :fromAt)
                      and (
                            :searchKeyword is null
                            or c.center_name like concat('%', :searchKeyword, '%')
                            or d.device_no like concat('%', :searchKeyword, '%')
                            or m.model_name like concat('%', :searchKeyword, '%')
                            or u.user_name like concat('%', :searchKeyword, '%')
                            or el.emergency_type_cd like concat('%', :searchKeyword, '%')
                            or el.severity_cd like concat('%', :searchKeyword, '%')
                            or el.action_status_cd like concat('%', :searchKeyword, '%')
                          )
                    order by el.occurred_at desc, el.emergency_log_id desc
                    """,
            countQuery = """
                    select count(*)
                    from emergency_log el
                    join device d
                      on d.device_id = el.device_id
                     and d.deleted_yn = 'N'
                     and d.active_yn = 'Y'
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
                    join app_user u
                      on u.user_id = el.user_id
                     and u.deleted_yn = 'N'
                     and u.active_yn = 'Y'
                    left join biometric_current_status bcs
                      on bcs.device_id = el.device_id
                     and bcs.user_id = el.user_id
                     and bcs.deleted_yn = 'N'
                     and bcs.active_yn = 'Y'
                    where el.deleted_yn = 'N'
                      and el.active_yn = 'Y'
                      and (:centerId is null or c.center_id = :centerId)
                      and (:modelId is null or m.model_id = :modelId)
                      and (:userId is null or u.user_id = :userId)
                      and (:emergencyTypeCd is null or el.emergency_type_cd = :emergencyTypeCd)
                      and (:severityCd is null or el.severity_cd = :severityCd)
                      and (:actionStatusCd is null or el.action_status_cd = :actionStatusCd)
                      and (:fromAt is null or el.occurred_at >= :fromAt)
                      and (
                            :searchKeyword is null
                            or c.center_name like concat('%', :searchKeyword, '%')
                            or d.device_no like concat('%', :searchKeyword, '%')
                            or m.model_name like concat('%', :searchKeyword, '%')
                            or u.user_name like concat('%', :searchKeyword, '%')
                            or el.emergency_type_cd like concat('%', :searchKeyword, '%')
                            or el.severity_cd like concat('%', :searchKeyword, '%')
                            or el.action_status_cd like concat('%', :searchKeyword, '%')
                          )
                    """,
            nativeQuery = true
    )
    Page<EmergencyListRow> searchEmergencies(
            @Param("centerId") Integer centerId,
            @Param("modelId") Integer modelId,
            @Param("userId") Integer userId,
            @Param("emergencyTypeCd") String emergencyTypeCd,
            @Param("severityCd") String severityCd,
            @Param("actionStatusCd") String actionStatusCd,
            @Param("searchKeyword") String searchKeyword,
            @Param("fromAt") LocalDateTime fromAt,
            Pageable pageable
    );
    @Query(value = """
        select
            el.emergency_log_id as emergencyLogId,

            d.device_id as deviceId,
            d.device_no as deviceNo,

            el.rental_id as rentalId,

            c.center_id as centerId,
            c.center_name as centerName,

            m.model_id as modelId,
            m.model_name as modelName,

            mv.model_version_id as modelVersionId,
            mv.model_version as modelVersion,

            u.user_id as userId,
            u.user_name as userName,
            u.user_phone as userPhone,

            el.emergency_type_cd as emergencyTypeCd,
            coalesce(emergency_type_dtl.code_name, el.emergency_type_cd) as emergencyTypeName,

            el.severity_cd as severityCd,
            coalesce(severity_dtl.code_name, el.severity_cd) as severityName,

            el.action_status_cd as actionStatusCd,
            coalesce(action_status_dtl.code_name, el.action_status_cd) as actionStatusName,

            el.resp_rate_at_event as respRateAtEvent,

            el.action_content as actionContent,

            el.occurred_at as occurredAt,

            bcs.location_address as recentLocationAddress,
            bcs.latitude as recentLatitude,
            bcs.longitude as recentLongitude,
            bcs.last_received_at as locationUpdatedAt,

            el.remark as remark,

            el.created_at as createdAt,
            el.updated_at as updatedAt

        from emergency_log el

        join device d
          on d.device_id = el.device_id
         and d.deleted_yn = 'N'
         and d.active_yn = 'Y'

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

        left join app_user u
          on u.user_id = el.user_id
         and u.deleted_yn = 'N'
         and u.active_yn = 'Y'

        left join biometric_current_status bcs
          on bcs.device_id = el.device_id
         and bcs.user_id = el.user_id
         and bcs.deleted_yn = 'N'
         and bcs.active_yn = 'Y'

        left join tb_code emergency_type_code
          on emergency_type_code.code_group_cd = 'EMERGENCY_TYPE'
         and emergency_type_code.deleted_yn = 'N'
         and emergency_type_code.active_yn = 'Y'

        left join tb_code_dtl emergency_type_dtl
          on emergency_type_dtl.code_id = emergency_type_code.code_id
         and emergency_type_dtl.code_value_cd = el.emergency_type_cd
         and emergency_type_dtl.deleted_yn = 'N'
         and emergency_type_dtl.active_yn = 'Y'

        left join tb_code severity_code
          on severity_code.code_group_cd = 'SEVERITY'
         and severity_code.deleted_yn = 'N'
         and severity_code.active_yn = 'Y'

        left join tb_code_dtl severity_dtl
          on severity_dtl.code_id = severity_code.code_id
         and severity_dtl.code_value_cd = el.severity_cd
         and severity_dtl.deleted_yn = 'N'
         and severity_dtl.active_yn = 'Y'

        left join tb_code action_status_code
          on action_status_code.code_group_cd = 'ACTION_STATUS'
         and action_status_code.deleted_yn = 'N'
         and action_status_code.active_yn = 'Y'

        left join tb_code_dtl action_status_dtl
          on action_status_dtl.code_id = action_status_code.code_id
         and action_status_dtl.code_value_cd = el.action_status_cd
         and action_status_dtl.deleted_yn = 'N'
         and action_status_dtl.active_yn = 'Y'

        where el.emergency_log_id = :emergencyLogId
          and el.deleted_yn = 'N'
          and el.active_yn = 'Y'
        """, nativeQuery = true)
    Optional<EmergencyDetailRow> findEmergencyDetailById(
            @Param("emergencyLogId") Long emergencyLogId
    );
    @Query(
            value = """
                select
                    el.emergency_log_id as emergencyLogId,

                    u.user_id as userId,
                    u.user_name as userName,
                    u.user_phone as userPhone,

                    d.device_id as deviceId,
                    d.device_no as deviceNo,

                    el.rental_id as rentalId,

                    c.center_id as centerId,
                    c.center_name as centerName,

                    m.model_id as modelId,
                    m.model_name as modelName,

                    mv.model_version_id as modelVersionId,
                    mv.model_version as modelVersion,

                    el.emergency_type_cd as emergencyTypeCd,
                    coalesce(emergency_type_dtl.code_name, el.emergency_type_cd) as emergencyTypeName,

                    el.severity_cd as severityCd,
                    coalesce(severity_dtl.code_name, el.severity_cd) as severityName,

                    el.action_status_cd as actionStatusCd,
                    coalesce(action_status_dtl.code_name, el.action_status_cd) as actionStatusName,

                    el.resp_rate_at_event as respRateAtEvent,
                    el.action_content as actionContent,

                    el.occurred_at as occurredAt,

                    bcs.location_address as recentLocationAddress,
                    bcs.latitude as recentLatitude,
                    bcs.longitude as recentLongitude,
                    bcs.last_received_at as locationUpdatedAt,

                    el.remark as remark,

                    el.created_at as createdAt,
                    el.updated_at as updatedAt

                from emergency_log el

                left join app_user u
                  on u.user_id = el.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'

                left join device d
                  on d.device_id = el.device_id
                 and d.deleted_yn = 'N'
                 and d.active_yn = 'Y'

                left join center c
                  on c.center_id = d.center_id
                 and c.deleted_yn = 'N'
                 and c.active_yn = 'Y'

                left join device_model_version mv
                  on mv.model_version_id = d.model_version_id
                 and mv.deleted_yn = 'N'
                 and mv.active_yn = 'Y'

                left join device_model m
                  on m.model_id = mv.model_id
                 and m.deleted_yn = 'N'
                 and m.active_yn = 'Y'

                left join biometric_current_status bcs
                  on bcs.device_id = el.device_id
                 and bcs.user_id = el.user_id
                 and bcs.deleted_yn = 'N'
                 and bcs.active_yn = 'Y'

                left join tb_code emergency_type_code
                  on emergency_type_code.code_group_cd = 'EMERGENCY_TYPE'
                 and emergency_type_code.deleted_yn = 'N'
                 and emergency_type_code.active_yn = 'Y'

                left join tb_code_dtl emergency_type_dtl
                  on emergency_type_dtl.code_id = emergency_type_code.code_id
                 and emergency_type_dtl.code_value_cd = el.emergency_type_cd
                 and emergency_type_dtl.deleted_yn = 'N'
                 and emergency_type_dtl.active_yn = 'Y'

                left join tb_code severity_code
                  on severity_code.code_group_cd = 'SEVERITY'
                 and severity_code.deleted_yn = 'N'
                 and severity_code.active_yn = 'Y'

                left join tb_code_dtl severity_dtl
                  on severity_dtl.code_id = severity_code.code_id
                 and severity_dtl.code_value_cd = el.severity_cd
                 and severity_dtl.deleted_yn = 'N'
                 and severity_dtl.active_yn = 'Y'

                left join tb_code action_status_code
                  on action_status_code.code_group_cd = 'ACTION_STATUS'
                 and action_status_code.deleted_yn = 'N'
                 and action_status_code.active_yn = 'Y'

                left join tb_code_dtl action_status_dtl
                  on action_status_dtl.code_id = action_status_code.code_id
                 and action_status_dtl.code_value_cd = el.action_status_cd
                 and action_status_dtl.deleted_yn = 'N'
                 and action_status_dtl.active_yn = 'Y'

                where el.user_id = :userId
                  and el.deleted_yn = 'N'
                  and el.active_yn = 'Y'
                  and (
                        :searchKeyword is null
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                        or el.emergency_type_cd like concat('%', :searchKeyword, '%')
                        or el.severity_cd like concat('%', :searchKeyword, '%')
                        or el.action_status_cd like concat('%', :searchKeyword, '%')
                      )
                order by el.occurred_at desc, el.emergency_log_id desc
                """,
            countQuery = """
                select count(*)
                from emergency_log el

                left join app_user u
                  on u.user_id = el.user_id
                 and u.deleted_yn = 'N'
                 and u.active_yn = 'Y'

                left join device d
                  on d.device_id = el.device_id
                 and d.deleted_yn = 'N'
                 and d.active_yn = 'Y'

                left join center c
                  on c.center_id = d.center_id
                 and c.deleted_yn = 'N'
                 and c.active_yn = 'Y'

                left join device_model_version mv
                  on mv.model_version_id = d.model_version_id
                 and mv.deleted_yn = 'N'
                 and mv.active_yn = 'Y'

                left join device_model m
                  on m.model_id = mv.model_id
                 and m.deleted_yn = 'N'
                 and m.active_yn = 'Y'

                where el.user_id = :userId
                  and el.deleted_yn = 'N'
                  and el.active_yn = 'Y'
                  and (
                        :searchKeyword is null
                        or d.device_no like concat('%', :searchKeyword, '%')
                        or c.center_name like concat('%', :searchKeyword, '%')
                        or m.model_name like concat('%', :searchKeyword, '%')
                        or el.emergency_type_cd like concat('%', :searchKeyword, '%')
                        or el.severity_cd like concat('%', :searchKeyword, '%')
                        or el.action_status_cd like concat('%', :searchKeyword, '%')
                      )
                """,
            nativeQuery = true
    )
    Page<EmergencyUserLogRow> findEmergencyLogsByUserId(
            @Param("userId") Integer userId,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );
    @Query(value = """
        select
            count(el.emergency_log_id) as totalCount,

            sum(case
                when date(el.occurred_at) = current_date()
                then 1 else 0
            end) as todayCount,

            sum(case
                when :recentFromAt is not null
                 and el.occurred_at >= :recentFromAt
                then 1 else 0
            end) as recentCount,

            sum(case
                when el.severity_cd in ('HIGH', 'CRITICAL', 'EMERGENCY')
                then 1 else 0
            end) as highSeverityCount,

            sum(case
                when el.action_status_cd is null
                  or el.action_status_cd not in ('COMPLETED', 'CLOSED', 'DONE', 'RESOLVED')
                then 1 else 0
            end) as pendingActionCount,

            sum(case
                when el.action_status_cd in ('COMPLETED', 'CLOSED', 'DONE', 'RESOLVED')
                then 1 else 0
            end) as completedActionCount

        from emergency_log el

        left join device d
          on d.device_id = el.device_id
         and d.deleted_yn = 'N'
         and d.active_yn = 'Y'

        left join center c
          on c.center_id = d.center_id
         and c.deleted_yn = 'N'
         and c.active_yn = 'Y'

        left join device_model_version mv
          on mv.model_version_id = d.model_version_id
         and mv.deleted_yn = 'N'
         and mv.active_yn = 'Y'

        left join device_model m
          on m.model_id = mv.model_id
         and m.deleted_yn = 'N'
         and m.active_yn = 'Y'

        left join app_user u
          on u.user_id = el.user_id
         and u.deleted_yn = 'N'
         and u.active_yn = 'Y'

        where el.deleted_yn = 'N'
          and el.active_yn = 'Y'
          and (:centerId is null or c.center_id = :centerId)
          and (:modelId is null or m.model_id = :modelId)
          and (:userId is null or el.user_id = :userId)
          and (:emergencyTypeCd is null or el.emergency_type_cd = :emergencyTypeCd)
          and (:severityCd is null or el.severity_cd = :severityCd)
          and (:actionStatusCd is null or el.action_status_cd = :actionStatusCd)
          and (
                :searchKeyword is null
                or c.center_name like concat('%', :searchKeyword, '%')
                or d.device_no like concat('%', :searchKeyword, '%')
                or m.model_name like concat('%', :searchKeyword, '%')
                or u.user_name like concat('%', :searchKeyword, '%')
                or el.emergency_type_cd like concat('%', :searchKeyword, '%')
                or el.severity_cd like concat('%', :searchKeyword, '%')
                or el.action_status_cd like concat('%', :searchKeyword, '%')
              )
        """, nativeQuery = true)
    EmergencyCountRow countEmergencyLogs(
            @Param("centerId") Integer centerId,
            @Param("modelId") Integer modelId,
            @Param("userId") Integer userId,
            @Param("emergencyTypeCd") String emergencyTypeCd,
            @Param("severityCd") String severityCd,
            @Param("actionStatusCd") String actionStatusCd,
            @Param("searchKeyword") String searchKeyword,
            @Param("recentFromAt") LocalDateTime recentFromAt
    );
    @Query("""
        select e
        from EmergencyLog e
        where e.emergencyLogId = :emergencyLogId
          and e.deletedYn = 'N'
          and e.activeYn = 'Y'
        """)
    Optional<EmergencyLog> findActiveLogById(@Param("emergencyLogId") Long emergencyLogId);

    @Query(value = """
        select count(*)
        from device
        where device_id = :deviceId
          and deleted_yn = 'N'
          and active_yn = 'Y'
        """, nativeQuery = true)
    long countActiveDeviceById(@Param("deviceId") Integer deviceId);

    @Query(value = """
        select count(*)
        from device_rental
        where rental_id = :rentalId
          and deleted_yn = 'N'
          and active_yn = 'Y'
        """, nativeQuery = true)
    long countActiveRentalById(@Param("rentalId") Long rentalId);

    @Query(value = """
        select count(*)
        from app_user
        where user_id = :userId
          and deleted_yn = 'N'
          and active_yn = 'Y'
        """, nativeQuery = true)
    long countActiveUserById(@Param("userId") Integer userId);

    @Query(value = """
        select count(*)
        from device_rental
        where rental_id = :rentalId
          and device_id = :deviceId
          and user_id = :userId
          and deleted_yn = 'N'
          and active_yn = 'Y'
        """, nativeQuery = true)
    long countActiveRentalMapping(
            @Param("rentalId") Long rentalId,
            @Param("deviceId") Integer deviceId,
            @Param("userId") Integer userId
    );
}